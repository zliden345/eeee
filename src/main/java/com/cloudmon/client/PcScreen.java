package com.cloudmon.client;

import com.cloudmon.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;
import java.util.List;

class PcScreen extends BaseScreen {
    private static int page = 0;
    private static int selected = -1;
    private final List<TeamState.Member> team, box;

    PcScreen(NbtCompound data) {
        super("ПК клаудмонов");
        team = TeamState.read((NbtList) data.get("team"));
        box = TeamState.read((NbtList) data.get("pc"));
        if (selected >= team.size()) selected = -1;
        page = Math.min(page, Math.max(0, (box.size() - 1) / 12));
    }

    private void add(String label, int x, int y, int w, boolean active, Runnable run) {
        var b = addDrawableChild(ButtonWidget.builder(Text.literal(label), w2 -> run.run()).dimensions(x, y, w, 20).build());
        b.active = active;
    }

    private static void send(String action, int arg) {
        ClientPlayNetworking.send(new Net.Action(action, arg));
    }

    @Override
    protected void init() {
        int x = width / 2 - 156, y = height / 2 - 100;
        for (int i = 0; i < team.size(); i++) {
            int n = i;
            TeamState.Member m = team.get(i);
            add((selected == i ? "> " : "") + m.species.title + " " + m.level, x, y + 14 + i * 22, 100, true, () -> {
                selected = selected == n ? -1 : n;
                clearAndInit();
            });
        }
        for (int i = page * 12; i < Math.min(box.size(), page * 12 + 12); i++) {
            int n = i, cell = i - page * 12;
            TeamState.Member m = box.get(i);
            add(m.species.title + " " + m.level, x + 108 + (cell % 2) * 103, y + 14 + (cell / 2) * 22, 101,
                selected >= 0 || team.size() < 6, () -> {
                    if (selected >= 0) send("swapPc", selected * 1000 + n);
                    else send("withdraw", n);
                });
        }
        add("В ПК", x, y + 150, 100, selected >= 0 && team.size() > 1, () -> {
            send("deposit", selected);
            selected = -1;
        });
        add("<", x + 108, y + 150, 40, page > 0, () -> { page--; clearAndInit(); });
        add(">", x + 272, y + 150, 40, (page + 1) * 12 < box.size(), () -> { page++; clearAndInit(); });
        add("Закрыть", x + 108, y + 176, 100, true, this::close);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = width / 2 - 156, y = height / 2 - 100;
        ctx.drawTextWithShadow(textRenderer, "Команда " + team.size() + "/6", x, y, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "ПК: " + box.size() + "  (стр. " + (page + 1) + ")", x + 108, y, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, selected >= 0 ? "Нажмите на клаудмона в ПК, чтобы поменять"
            : "Выберите своего для обмена или возьмите из ПК", width / 2, y - 14, 0xFFFF88);
        if (selected >= 0) preview(ctx, team.get(selected).species, x + 320, y + 30, 60, 80, 28, mx, my);
    }
}
