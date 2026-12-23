package com.cloudmon;

import java.util.List;
import static com.cloudmon.Element.*;

public enum Species {
    FIREROD("firerod", "Файерод", FIRE, 100, 60,
        new Move("Искровой укус", FIRE, 22, 95, 0), new Move("Огненный хвост", FIRE, 32, 80, 0),
        new Move("Жаркое дыхание", FIRE, 26, 90, 0), new Move("Бросок", NORMAL, 18, 100, 0)),
    AKVAN("akvan", "Акван", WATER, 115, 45,
        new Move("Пузыри", WATER, 22, 100, 0), new Move("Большая волна", WATER, 34, 75, 0),
        new Move("Удар плавником", NORMAL, 18, 100, 0), new Move("Весёлая улыбка", NORMAL, 0, 100, 25)),
    MUSTAFRA("mustafra", "Мустафра", GRASS, 125, 35,
        new Move("Травяной хлыст", GRASS, 24, 95, 0), new Move("Листопад", GRASS, 30, 85, 0),
        new Move("Цветение", GRASS, 0, 100, 30), new Move("Бодание", NORMAL, 20, 95, 0)),
    BLITZ("blitz", "Блиц", ELECTRIC, 90, 80,
        new Move("Разряд", ELECTRIC, 24, 95, 0), new Move("Молния", ELECTRIC, 36, 70, 0),
        new Move("Царапка", NORMAL, 18, 100, 0), new Move("Быстрый прыжок", NORMAL, 22, 90, 0));

    public final String id, title;
    public final Element element;
    public final int hp, speed;
    public final List<Move> moves;

    Species(String id, String title, Element element, int hp, int speed, Move... moves) {
        this.id = id; this.title = title; this.element = element;
        this.hp = hp; this.speed = speed; this.moves = List.of(moves);
    }

    public static Species byId(String id) {
        for (Species s : values()) if (s.id.equals(id)) return s;
        return FIREROD;
    }
}
