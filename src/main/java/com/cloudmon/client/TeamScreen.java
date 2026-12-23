package com.cloudmon.client;

import com.cloudmon.Species;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import com.cloudmon.TeamState;
import net.minecraft.text.Text;
import java.util.*;

/** Выбор стартового клаудмона и управление командой. */
class TeamScreen extends BaseScreen {
    private final boolean starter, out;
    private final List<Species> list = new ArrayList<>();
    private final List<TeamState.Member> members = new ArrayList<>();

    TeamScreen(NbtCompound data) {
        super("Клаудмоны");
        starter = data.getString("screen").equals("starter");
        out = data.getBoolean("out");
        if (starter) list.addAll(List.of(Species.values()).subList(0, 4));
        else {
            members.addAll(TeamState.read((net.minecraft.nbt.NbtList) data.get("team")));
            members.forEach(m -> list.add(m.species));
        }
    }

    private int columns() { return starter ? 4 : 3; }
    private int cardX(int i) { return width / 2 - columns() * 52 + (i % columns()) * 104 + 2; }
    private int cardY(int i) { return height / 2 - 92 + (i / columns()) * 98; }

    @Override
    protected void init() {
        for (int i = 0; i < list.size(); i++) {
            String label = starter ? "Выбрать" : i == 0 ? "Активный" : "Сделать активным";
            var b = button(Text.literal(label), cardX(i) + 2, cardY(i) + 72, 96, starter ? "starter" : "select", i);
            b.active = starter || i != 0;
        }
        if (!starter) button(Text.literal(out ? "Отозвать (R)" : "Призвать (R)"), width / 2 - 70, height / 2 + 106, 140, "toggle", 0);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        for (int i = 0; i < list.size(); i++)
            panel(ctx, cardX(i), cardY(i), 100, 94, color(list.get(i).element));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, starter ? "Выберите первого клаудмона" : "Ваша команда",
            width / 2, height / 2 - 108, 0xFFFFFF);
        for (int i = 0; i < list.size(); i++) {
            Species s = list.get(i);
            if (!starter) {
                TeamState.Member m = members.get(i);
                ctx.drawTextWithShadow(textRenderer, "HP " + m.hp() + "/" + m.maxHp(), cardX(i) + 4, cardY(i) + 58, 0xAAFFAA);
                ctx.fill(cardX(i) + 4, cardY(i) + 68, cardX(i) + 96, cardY(i) + 70, 0xFF000000);
                ctx.fill(cardX(i) + 4, cardY(i) + 68, cardX(i) + 4 + 92 * m.xp / m.needXp(), cardY(i) + 70, 0xFF55CCFF);
            }
            ctx.drawCenteredTextWithShadow(textRenderer, starter ? s.title : s.title + " · ур. " + members.get(i).level + (members.get(i).fainted ? " ✖" : ""), cardX(i) + 50, cardY(i) + 4, color(s.element));
            preview(ctx, s, cardX(i) + 5, cardY(i) + 14, 90, 54, 30, mx, my);
        }
    }
}
