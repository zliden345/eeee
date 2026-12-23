package com.cloudmon.client;

import com.cloudmon.Move;
import com.cloudmon.Species;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;
import java.util.*;

class BattleScreen extends BaseScreen {
    private final List<Species> team = new ArrayList<>();
    private final int[] hp;
    private final int active, foeHp, balls;
    private final Species foe;
    private final boolean over;
    private final String[] log;

    BattleScreen(NbtCompound data) {
        super("Бой");
        NbtList ids = data.getList("team", 8);
        for (int i = 0; i < ids.size(); i++) team.add(Species.byId(ids.getString(i)));
        hp = data.getIntArray("hp");
        active = data.getInt("active");
        foe = Species.byId(data.getString("foe"));
        foeHp = data.getInt("foeHp");
        balls = data.getInt("balls");
        over = data.getBoolean("over");
        log = data.getString("log").split("\n");
    }

    private int left() { return width / 2 - 160; }
    private int top() { return Math.max(2, height / 2 - 114); }

    @Override
    protected void init() {
        int x = left(), y = top();
        if (over) {
            addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(width / 2 - 60, y + 160, 120, 20).build());
            return;
        }
        Species mine = team.get(active);
        for (int i = 0; i < 4; i++) {
            Move m = mine.moves.get(i);
            String info = m.heal() > 0 ? " +" + m.heal() + " HP" : " " + m.power() + " · " + m.accuracy() + "%";
            var b = button(Text.literal(m.name() + info), x + (i % 2) * 161, y + 138 + (i / 2) * 22, 159, "move", i);
            b.active = hp[active] > 0;
        }
        button(Text.literal("Клаудбол ×" + balls), x, y + 184, 159, "ball", 0);
        button(Text.literal("Сбежать"), x + 161, y + 184, 159, "run", 0);
        for (int i = 0; i < team.size(); i++) {
            var b = button(Text.literal(team.get(i).title), x + i * 54, y + 208, 52, "switch", i);
            b.active = i != active && hp[i] > 0;
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        int x = left(), y = top();
        panel(ctx, x, y, 156, 100, color(team.get(active).element));
        panel(ctx, x + 164, y, 156, 100, color(foe.element));
        panel(ctx, x, y + 104, 320, 30, 0xFF667799);
    }

    private void card(DrawContext ctx, Species s, int health, int x, int y, float mx, float my) {
        ctx.drawTextWithShadow(textRenderer, s.title, x + 6, y + 4, color(s.element));
        ctx.drawTextWithShadow(textRenderer, health + "/" + s.hp, x + 112, y + 4, 0xFFFFFF);
        int width = 144 * health / s.hp;
        int bar = health > s.hp / 2 ? 0xFF44DD55 : health > s.hp / 4 ? 0xFFEECC33 : 0xFFEE4444;
        ctx.fill(x + 6, y + 15, x + 150, y + 20, 0xFF000000);
        ctx.fill(x + 6, y + 15, x + 6 + width, y + 20, bar);
        preview(ctx, s, x + 8, y + 24, 140, 72, 40, mx, my);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = left(), y = top();
        // Модели смотрят друг на друга.
        card(ctx, team.get(active), hp[active], x, y, x + 260, y + 60);
        card(ctx, foe, foeHp, x + 164, y, x + 60, y + 60);
        for (int i = 0; i < log.length; i++)
            ctx.drawTextWithShadow(textRenderer, log[i], x + 5, y + 105 + i * 10, 0xFFFFFF);
    }
}
