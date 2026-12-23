package com.cloudmon.client;

import com.cloudmon.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.SpawnReason;
import net.minecraft.world.World;
import java.util.*;

/** Список команды с моделями в левом верхнем углу. */
final class TeamHud {
    static List<TeamState.Member> team = List.of();
    static boolean visible = true;
    private static final Map<Species, CloudmonEntity> MODELS = new EnumMap<>(Species.class);
    private static World world;

    static void render(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!visible || client.world == null || client.options.hudHidden || client.currentScreen != null) return;
        if (world != client.world) { MODELS.clear(); world = client.world; }
        for (int i = 0; i < team.size(); i++) {
            TeamState.Member m = team.get(i);
            int y = 4 + i * 30;
            ctx.fill(4, y, 132, y + 28, i == 0 ? 0xC0305080 : 0x90101820);
            ctx.fill(4, y, 6, y + 28, BaseScreen.color(m.species.element));
            CloudmonEntity e = MODELS.computeIfAbsent(m.species,
                k -> CloudmonMod.TYPES.get(k).create(client.world, SpawnReason.LOAD));
            if (e != null) InventoryScreen.drawEntity(ctx, 7, y, 37, y + 28, 15, 0.0625f, 60, y + 14, e);
            ctx.drawTextWithShadow(client.textRenderer, m.species.title, 40, y + 4, 0xFFFFFF);
            ctx.drawTextWithShadow(client.textRenderer, m.fainted ? "Без сил" : "Ур." + m.level + "  " + m.hp() + "/" + m.maxHp(), 40, y + 14, m.fainted ? 0xFF5555 : 0xBBDDFF);
            ctx.fill(40, y + 24, 100, y + 26, 0xFF000000);
            ctx.fill(40, y + 24, 40 + 60 * m.xp / m.needXp(), y + 26, 0xFF55CCFF);
        }
    }
}
