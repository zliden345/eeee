package com.cloudmon;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;
import java.util.*;

public final class Menus {
    public static void open(ServerPlayerEntity p) {
        if (Battles.busy(p.getUuid())) { Battles.send(p); return; }
        List<TeamState.Member> team = TeamState.get(p.server).team(p.getUuid());
        for (int i = 0; i < team.size(); i++) {
            if (!team.get(i).pending()) continue;
            NbtCompound learn = new NbtCompound();
            learn.putString("screen", "learn");
            learn.put("team", TeamState.write(team));
            learn.putInt("index", i);
            ServerPlayNetworking.send(p, new Net.State(learn));
            return;
        }
        NbtCompound data = new NbtCompound();
        data.putString("screen", team.isEmpty() ? "starter" : "team");
        data.put("team", TeamState.write(team));
        data.putBoolean("out", Companions.isOut(p.getUuid()));
        ServerPlayNetworking.send(p, new Net.State(data));
    }

    /** Обновляет панель команды на экране игрока. */
    public static void sync(ServerPlayerEntity p) {
        NbtCompound data = new NbtCompound();
        data.putString("screen", "hud");
        data.put("team", TeamState.write(TeamState.get(p.server).team(p.getUuid())));
        ServerPlayNetworking.send(p, new Net.State(data));
    }

    private static void changed(ServerPlayerEntity p, TeamState state) {
        state.markDirty();
        Companions.recall(p.getUuid());
        sync(p);
        pc(p);
    }

    public static void pc(ServerPlayerEntity p) {
        TeamState state = TeamState.get(p.server);
        NbtCompound data = new NbtCompound();
        data.putString("screen", "pc");
        data.put("team", TeamState.write(state.team(p.getUuid())));
        data.put("pc", TeamState.write(state.pc(p.getUuid())));
        ServerPlayNetworking.send(p, new Net.State(data));
    }

    public static void stats(ServerPlayerEntity p) {
        List<TeamState.Member> team = TeamState.get(p.server).team(p.getUuid());
        if (team.isEmpty()) return;
        NbtCompound data = new NbtCompound();
        data.putString("screen", "stats");
        data.put("team", TeamState.write(team));
        ServerPlayNetworking.send(p, new Net.State(data));
    }

    public static void handle(ServerPlayerEntity p, String type, int arg) {
        TeamState state = TeamState.get(p.server);
        List<TeamState.Member> team = state.team(p.getUuid());
        switch (type) {
            case "menu" -> open(p);
            case "summon" -> Companions.toggle(p);
            case "toggle" -> { Companions.toggle(p); open(p); }
            case "starter" -> {
                if (!team.isEmpty() || arg < 0 || arg >= 4) return;
                team.add(new TeamState.Member(Species.values()[arg], 5));
                sync(p);
                state.markDirty();
                p.getInventory().offerOrDrop(new ItemStack(CloudmonMod.CLOUDBALL, 10));
                p.getInventory().offerOrDrop(new ItemStack(CloudmonMod.HEALER));
                p.getInventory().offerOrDrop(new ItemStack(CloudmonMod.PC));
                Chat.say(p, "Выбран " + team.get(0).species.title + "! R — призвать, G — меню.", Formatting.GREEN);
                Companions.summon(p);
                open(p);
            }
            case "select" -> {
                if (Battles.busy(p.getUuid()) || arg < 0 || arg >= team.size()) return;
                Collections.swap(team, 0, arg);
                sync(p);
                state.markDirty();
                if (Companions.isOut(p.getUuid())) Companions.summon(p);
                open(p);
            }
            case "learn" -> {
                int i = arg / 10, slot = arg % 10;
                if (i < 0 || i >= team.size() || !team.get(i).pending()) return;
                TeamState.Member m = team.get(i);
                int chosen = slot >= 0 && slot < 4 ? slot : -1;
                if (m.slot == -2) m.slot = chosen;
                else m.slot2 = chosen == m.slot ? -1 : chosen;
                state.markDirty();
                sync(p);
                open(p);
            }
            case "ride" -> Companions.ride(p);
            case "deposit" -> {
                if (Battles.busy(p.getUuid()) || team.size() <= 1 || arg < 0 || arg >= team.size()) return;
                if (state.pc(p.getUuid()).size() >= 120) return;
                state.pc(p.getUuid()).add(team.remove(arg));
                changed(p, state);
            }
            case "withdraw" -> {
                List<TeamState.Member> box = state.pc(p.getUuid());
                if (Battles.busy(p.getUuid()) || team.size() >= 6 || arg < 0 || arg >= box.size()) return;
                team.add(box.remove(arg));
                changed(p, state);
            }
            case "swapPc" -> {
                List<TeamState.Member> box = state.pc(p.getUuid());
                int t = arg / 1000, c = arg % 1000;
                if (Battles.busy(p.getUuid()) || t < 0 || t >= team.size() || c >= box.size()) return;
                team.set(t, box.set(c, team.get(t)));
                changed(p, state);
            }
            case "move" -> Battles.move(p, arg);
            case "switch" -> Battles.swap(p, arg);
            case "ball" -> Battles.useBall(p);
            case "run" -> Battles.run(p);
        }
    }
}
