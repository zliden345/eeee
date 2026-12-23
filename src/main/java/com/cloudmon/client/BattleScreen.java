package com.cloudmon.client;

import com.cloudmon.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;
import java.util.*;

class BattleScreen extends BaseScreen {
    private final List<TeamState.Member> team;
    private final int[] hp;
    private final int active, foeHp, foeLevel, balls, startMy, startFoe;
    private final Species foe;
    private final boolean over, learn;
    private final String[] log;
    private final NbtList events;
    private final long opened = Util.getMeasuringTimeMs();
    private final List<ButtonWidget> usable = new ArrayList<>();

    BattleScreen(NbtCompound data) {
        super("Бой");
        team = TeamState.read((NbtList) data.get("team"));
        hp = data.getIntArray("hp");
        active = data.getInt("active");
        foe = Species.byId(data.getString("foe"));
        foeHp = data.getInt("foeHp");
        foeLevel = data.getInt("foeLevel");
        startMy = data.getInt("startMy");
        startFoe = data.getInt("startFoe");
        events = data.getList("events", 10);
        balls = data.getInt("balls");
        over = data.getBoolean("over");
        learn = data.getBoolean("learn");
        log = data.getString("log").split("\n");
    }

    private int left() { return width / 2 - 160; }
    private int top() { return Math.max(2, height / 2 - 114); }

    private static long duration(NbtCompound e) { return e.getString("type").equals("ball") ? 2400 : 700; }

    private boolean animating() {
        long total = 0;
        for (int i = 0; i < events.size(); i++) total += duration(events.getCompound(i));
        return Util.getMeasuringTimeMs() - opened < total;
    }

    @Override
    protected void init() {
        usable.clear();
        int x = left(), y = top();
        if (over) {
            usable.add(addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> {
                close();
                if (learn) net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new Net.Action("menu", 0));
            })
                .dimensions(width / 2 - 60, y + 160, 120, 20).build()));
        } else {
            List<Move> moves = team.get(active).moves();
            for (int i = 0; i < 4; i++) {
                Move m = moves.get(i);
                String info = m.heal() > 0 ? " +" + m.heal() + " HP" : " " + m.power() + " · " + m.accuracy() + "%";
                var b = button(Text.literal(m.name() + info), x + (i % 2) * 161, y + 138 + (i / 2) * 22, 159, "move", i);
                if (hp[active] > 0) usable.add(b); else b.active = false;
            }
            usable.add(button(Text.literal("Клаудбол ×" + balls), x, y + 184, 159, "ball", 0));
            usable.add(button(Text.literal("Сбежать"), x + 161, y + 184, 159, "run", 0));
            for (int i = 0; i < team.size(); i++) {
                var b = button(Text.literal(team.get(i).species.title), x + i * 54, y + 208, 52, "switch", i);
                if (i != active && hp[i] > 0) usable.add(b); else b.active = false;
            }
        }
        boolean wait = animating();
        usable.forEach(b -> b.active = !wait);
    }

    @Override
    public void tick() {
        boolean wait = animating();
        usable.forEach(b -> b.active = !wait);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        int x = left(), y = top();
        panel(ctx, x, y, 156, 100, color(team.get(active).species.element));
        panel(ctx, x + 164, y, 156, 100, color(foe.element));
        panel(ctx, x, y + 104, 320, 30, 0xFF667799);
    }

    private void card(DrawContext ctx, Species s, int level, int health, int max, int x, int y,
                      int shake, boolean model, float mx, float my) {
        ctx.drawTextWithShadow(textRenderer, s.title + " " + level, x + 6, y + 4, color(s.element));
        ctx.drawTextWithShadow(textRenderer, health + "/" + max, x + 112, y + 4, 0xFFFFFF);
        int bar = health > max / 2 ? 0xFF44DD55 : health > max / 4 ? 0xFFEECC33 : 0xFFEE4444;
        ctx.fill(x + 6, y + 15, x + 150, y + 20, 0xFF000000);
        ctx.fill(x + 6, y + 15, x + 6 + Math.min(144, 144 * health / max), y + 20, bar);
        if (model) preview(ctx, s, x + 8 + shake, y + 24, 140, 72, 36, mx + shake, my);
    }

    private static void square(DrawContext ctx, float x, float y, int r, int color) {
        ctx.fill((int) x - r, (int) y - r, (int) x + r, (int) y + r, color);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = left(), y = top();

        // Ищем текущее событие анимации и здоровье на этот момент.
        long time = Util.getMeasuringTimeMs() - opened;
        int myNow = startMy, foeNow = startFoe;
        NbtCompound now = null;
        float t = 0;
        boolean caught = false;
        for (int i = 0; i < events.size(); i++) {
            NbtCompound e = events.getCompound(i);
            if (time < duration(e)) { now = e; t = (float) time / duration(e); break; }
            time -= duration(e);
            myNow = e.getInt("my");
            foeNow = e.getInt("foe");
            if (e.getString("type").equals("ball") && e.getBoolean("ok")) caught = true;
        }
        if (now == null) { myNow = hp[active]; foeNow = foeHp; }

        String type = now == null ? "" : now.getString("type");
        boolean me = now != null && now.getBoolean("me");
        boolean hit = type.equals("attack") && t > 0.6f;
        int shake = hit ? (int) (Math.sin(t * 60) * 5) : 0;
        boolean inBall = type.equals("ball") && t > 0.3f && (t < 0.85f || now.getBoolean("ok"));

        TeamState.Member member = team.get(active);
        card(ctx, member.species, member.level, myNow, member.maxHp(), x, y,
            hit && !me ? shake : 0, true, x + 260, y + 60);
        card(ctx, foe, foeLevel, foeNow, TeamState.Member.maxHp(foe, foeLevel), x + 164, y,
            hit && me ? shake : 0, !inBall && !caught, x + 60, y + 60);
        for (int i = 0; i < log.length; i++)
            ctx.drawTextWithShadow(textRenderer, now == null ? log[i] : "...", x + 5, y + 105 + i * 10, 0xFFFFFF);
        if (now == null) return;

        float fromX = me ? x + 78 : x + 242, toX = me ? x + 242 : x + 78, midY = y + 60;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 300);
        if (type.equals("attack") && t <= 0.65f) {
            int c = color(Element.values()[now.getInt("element")]);
            for (int i = 0; i < 6; i++) {
                float p = Math.max(0, t / 0.65f - i * 0.06f);
                square(ctx, fromX + (toX - fromX) * p, midY + (float) Math.sin(p * 18 + i) * 6, 6 - i, c);
            }
        } else if (hit) {
            int c = color(Element.values()[now.getInt("element")]);
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5;
                float r = (t - 0.6f) * 100;
                square(ctx, toX + (float) Math.cos(a) * r, midY + (float) Math.sin(a) * r, 3, c);
            }
        } else if (type.equals("heal")) {
            for (int i = 0; i < 7; i++) {
                float px = fromX - 30 + i * 10, py = midY + 30 - ((t * 60 + i * 13) % 60);
                ctx.fill((int) px - 1, (int) py - 4, (int) px + 1, (int) py + 4, 0xFF66FF88);
                ctx.fill((int) px - 4, (int) py - 1, (int) px + 4, (int) py + 1, 0xFF66FF88);
            }
        } else if (type.equals("miss")) {
            ctx.drawCenteredTextWithShadow(textRenderer, "Мимо!", (int) toX, (int) (midY - t * 20), 0xFFFFFF);
        } else if (type.equals("ball")) {
            float bx = x + 242, by = midY + 10, angle = 0;
            if (t < 0.3f) {
                // Бросок по дуге с вращением.
                float p = t / 0.3f;
                bx = x + 40 + (202 * p);
                by = midY + 10 - (float) Math.sin(p * Math.PI) * 55;
                angle = p * 720;
            } else if (t < 0.85f) {
                angle = (float) Math.sin((t - 0.3f) * 34) * 28;
            }
            if (t < 0.85f || now.getBoolean("ok")) {
                ctx.getMatrices().push();
                ctx.getMatrices().translate(bx, by, 0);
                ctx.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
                ctx.getMatrices().scale(2, 2, 1);
                ctx.drawItem(new ItemStack(CloudmonMod.CLOUDBALL), -8, -8);
                ctx.getMatrices().pop();
            }
            if (t >= 0.85f) {
                int c = now.getBoolean("ok") ? 0xFFFFDD44 : 0xFFFFFFFF;
                for (int i = 0; i < 12; i++) {
                    double a = i * Math.PI / 6;
                    float r = (t - 0.85f) * 260;
                    square(ctx, x + 242 + (float) Math.cos(a) * r, midY + (float) Math.sin(a) * r, 2, c);
                }
            }
        }
        ctx.getMatrices().pop();
    }
}
