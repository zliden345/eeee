package com.cloudmon.client;

import com.cloudmon.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

class StatsScreen extends BaseScreen {
    private final TeamState.Member m;

    StatsScreen(NbtCompound data) {
        super("Характеристики");
        m = TeamState.read((NbtList) data.get("team")).get(0);
    }

    @Override
    protected void init() {
        int y = height / 2 + 88;
        if (m.species.rideable()) addDrawableChild(ButtonWidget.builder(Text.literal("Оседлать"), b -> {
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new Net.Action("ride", 0));
            close();
        }).dimensions(width / 2 - 154, y, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
            .dimensions(width / 2 + 4, y, 150, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        panel(ctx, width / 2 - 154, height / 2 - 100, 308, 182, color(m.species.element));
    }

    private void line(DrawContext ctx, String text, int x, int y, int color) {
        ctx.drawTextWithShadow(textRenderer, text, x, y, color);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = width / 2 - 146, y = height / 2 - 92;
        line(ctx, m.species.title, x, y, color(m.species.element));
        preview(ctx, m.species, x, y + 14, 120, 90, 45, mx, my);
        int sx = x + 130;
        line(ctx, "Тип: " + m.species.types(), sx, y, 0xFFFFFF);
        line(ctx, "Уровень: " + m.level, sx, y + 14, 0xFFFFFF);
        line(ctx, "Опыт: " + m.xp + " / " + m.needXp(), sx, y + 28, 0x88DDFF);
        line(ctx, "Здоровье: " + m.hp() + " / " + m.maxHp(), sx, y + 42, 0xAAFFAA);
        line(ctx, "Сила атак: " + Math.round(100 * TeamState.Member.power(m.level)) + "%", sx, y + 56, 0xFFCC99);
        line(ctx, "Скорость: " + m.species.speed, sx, y + 70, 0xFFFF99);
        if (m.species.evolution() != null)
            line(ctx, "Эволюция: уровень " + m.species.evolveLevel(), sx, y + 84, 0xDDAAFF);
        var moves = m.moves();
        for (int i = 0; i < moves.size(); i++) {
            Move move = moves.get(i);
            line(ctx, move.name() + " (" + move.element().title() + ") "
                + (move.heal() > 0 ? "+" + move.heal() + " HP" : move.power() + " · " + move.accuracy() + "%"),
                x, y + 114 + i * 13, color(move.element()));
        }
    }
}
