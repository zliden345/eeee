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
        List<Species> team = TeamState.get(p.server).team(p.getUuid());
        NbtCompound data = new NbtCompound();
        data.putString("screen", team.isEmpty() ? "starter" : "team");
        data.put("team", ids(team));
        data.putBoolean("out", Companions.isOut(p.getUuid()));
        ServerPlayNetworking.send(p, new Net.State(data));
    }

    public static NbtList ids(List<Species> team) {
        NbtList list = new NbtList();
        team.forEach(s -> list.add(NbtString.of(s.id)));
        return list;
    }

    public static void handle(ServerPlayerEntity p, String type, int arg) {
        TeamState state = TeamState.get(p.server);
        List<Species> team = state.team(p.getUuid());
        switch (type) {
            case "menu" -> open(p);
            case "summon" -> Companions.toggle(p);
            case "toggle" -> { Companions.toggle(p); open(p); }
            case "starter" -> {
                if (!team.isEmpty() || arg < 0 || arg >= Species.values().length) return;
                team.add(Species.values()[arg]);
                state.markDirty();
                p.getInventory().offerOrDrop(new ItemStack(CloudmonMod.CLOUDBALL, 10));
                Chat.say(p, "Выбран " + team.get(0).title + "! R — призвать, G — меню.", Formatting.GREEN);
                Companions.summon(p);
                open(p);
            }
            case "select" -> {
                if (Battles.busy(p.getUuid()) || arg < 0 || arg >= team.size()) return;
                Collections.swap(team, 0, arg);
                state.markDirty();
                if (Companions.isOut(p.getUuid())) Companions.summon(p);
                open(p);
            }
            case "move" -> Battles.move(p, arg);
            case "switch" -> Battles.swap(p, arg);
            case "ball" -> Battles.useBall(p);
            case "run" -> Battles.run(p);
        }
    }
}
