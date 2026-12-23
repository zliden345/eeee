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
            if (team.get(i).slot != -2) continue;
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
                if (i < 0 || i >= team.size() || team.get(i).slot != -2) return;
                team.get(i).slot = slot >= 0 && slot < 4 ? slot : -1;
                state.markDirty();
                sync(p);
                open(p);
            }
            case "move" -> Battles.move(p, arg);
            case "switch" -> Battles.swap(p, arg);
            case "ball" -> Battles.useBall(p);
            case "run" -> Battles.run(p);
        }
    }
}
