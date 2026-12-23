package com.cloudmon.client;

import com.cloudmon.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

/** После эволюции: какую атаку заменить. */
class LearnScreen extends BaseScreen {
    private final TeamState.Member member;
    private final int index;
    private final Move offered;

    LearnScreen(NbtCompound data) {
        super("Новая атака");
        index = data.getInt("index");
        member = TeamState.read((NbtList) data.get("team")).get(index);
        offered = member.slot == -2 ? member.species.newMove : member.species.secondMove();
    }

    @Override
    protected void init() {
        for (int i = 0; i < 4; i++) {
            Move m = member.moves().get(i);
            var b = button(Text.literal("Заменить: " + m.name()), width / 2 - 90, height / 2 + 4 + i * 22, 180, "learn", index * 10 + i);
            // Только что выученную атаку второй заменой не стираем.
            b.active = !(member.slot != -2 && member.slot == i);
        }
        button(Text.literal("Не учить"), width / 2 - 90, height / 2 + 96, 180, "learn", index * 10 + 4);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, member.species.base.title + " эволюционировал в "
            + member.species.title + "!", width / 2, height / 2 - 104, color(member.species.element));
        preview(ctx, member.species, width / 2 - 70, height / 2 - 92, 140, 74, 40, mx, my);
        ctx.drawCenteredTextWithShadow(textRenderer, "Новая атака: " + offered.name() + " " + offered.power()
            + " · " + offered.accuracy() + "%", width / 2, height / 2 - 10, 0xFFFF88);
    }
}
