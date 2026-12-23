package com.cloudmon.client;

import com.cloudmon.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.SpawnReason;
import net.minecraft.text.Text;
import java.util.*;

abstract class BaseScreen extends Screen {
    private final Map<Species, CloudmonEntity> previews = new EnumMap<>(Species.class);

    BaseScreen(String title) { super(Text.literal(title)); }

    ButtonWidget button(Text label, int x, int y, int w, String action, int arg) {
        return addDrawableChild(ButtonWidget.builder(label,
            b -> ClientPlayNetworking.send(new Net.Action(action, arg))).dimensions(x, y, w, 20).build());
    }

    void panel(DrawContext ctx, int x, int y, int w, int h, int accent) {
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, accent);
        ctx.fill(x, y, x + w, y + h, 0xF0182030);
    }

    /** 3D-модель клаудмона, поворачивается за мышью. */
    void preview(DrawContext ctx, Species s, int x, int y, int w, int h, int size, float mx, float my) {
        CloudmonEntity e = previews.computeIfAbsent(s, k -> CloudmonMod.TYPES.get(k).create(client.world, SpawnReason.LOAD));
        if (e != null) InventoryScreen.drawEntity(ctx, x, y, x + w, y + h, size, 0.0625f, mx, my, e);
    }

    static int color(Element e) {
        return switch (e) {
            case FIRE -> 0xFFFF6644;
            case WATER -> 0xFF55AAFF;
            case GRASS -> 0xFF66DD66;
            case ELECTRIC -> 0xFFFFDD33;
            case NORMAL -> 0xFFDDDDDD;
            case ICE -> 0xFFAAEEFF;
            case ROCK -> 0xFFBBAA88;
            case FIGHT -> 0xFFDD7755;
            case DARK -> 0xFFAA77DD;
        };
    }

    @Override
    public boolean shouldPause() { return false; }
}
