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
        new Move("Царапка", NORMAL, 18, 100, 0), new Move("Быстрый прыжок", NORMAL, 22, 90, 0)),
    UGOLEK("ugolek", "Уголёк", FIRE, 95, 65,
        new Move("Уголёк-бросок", FIRE, 23, 95, 0), new Move("Вспышка", FIRE, 33, 75, 0),
        new Move("Теплый сон", FIRE, 0, 100, 22), new Move("Толчок", NORMAL, 19, 100, 0)),
    BUL("bul", "Буль", WATER, 110, 50,
        new Move("Плевок водой", WATER, 24, 95, 0), new Move("Ливень", WATER, 32, 80, 0),
        new Move("Прыжок", NORMAL, 20, 95, 0), new Move("Кваканье", NORMAL, 16, 100, 0)),
    SNEZHIK("snezhik", "Снежик", ICE, 105, 55,
        new Move("Снежок", ICE, 23, 100, 0), new Move("Метель", ICE, 34, 75, 0),
        new Move("Ледяной клюв", ICE, 27, 90, 0), new Move("Шлепок", NORMAL, 18, 100, 0)),
    KAMNYUK("kamnyuk", "Камнюк", ROCK, 135, 25,
        new Move("Камнепад", ROCK, 33, 80, 0), new Move("Каменный кулак", ROCK, 26, 95, 0),
        new Move("Отдых", ROCK, 0, 100, 30), new Move("Таран", NORMAL, 22, 90, 0)),
    AKVARIO("akvario", "Акварио", AKVAN, 160, 55, new Move("Цунами", WATER, 44, 80, 0)),
    BULKON("bulkon", "Булькон", BUL, 145, 75, new Move("Водный сюрикен", WATER, 40, 92, 0)),
    LIGHTBLITZ("lightblitz", "Лайтблиц", BLITZ, 130, 95, new Move("Громовой рывок", ELECTRIC, 42, 85, 0)),
    ROK("rok", "Рок", KAMNYUK, 185, 40, new Move("Рог-таран", ROCK, 44, 80, 0)),
    AISPIN("aispin", "Айспин", SNEZHIK, 150, 60, new Move("Ледяная буря", ICE, 42, 85, 0)),
    FAIKOAL("faikoal", "Файкоал", UGOLEK, 135, 80, new Move("Огненный вихрь", FIRE, 42, 85, 0)),
    BIGBUL("bigbul", "Бигбул", MUSTAFRA, 180, 45, new Move("Ярость чащи", GRASS, 43, 85, 0)),
    FIREWOLF("firewolf", "Файервулф", FIREROD, 175, 80, new Move("Волчье пламя", FIRE, 40, 90, 0)),
    FITFOT("fitfot", "Фит-Фот", FIGHT, 125, 55,
        new Move("Хук", FIGHT, 26, 95, 0), new Move("Мощный апперкот", FIGHT, 35, 75, 0),
        new Move("Водяной кулак", WATER, 28, 90, 0), new Move("Брызги", WATER, 20, 100, 0)),
    TURTOL("turtol", "Туртол", GRASS, 130, 30,
        new Move("Лиана", GRASS, 25, 95, 0), new Move("Семенная бомба", GRASS, 33, 80, 0),
        new Move("Панцирный отдых", GRASS, 0, 100, 28), new Move("Удар панцирем", NORMAL, 22, 95, 0)),
    NIGHT("night", "Найт", DARK, 100, 75,
        new Move("Теневые когти", DARK, 27, 95, 0), new Move("Жуткая улыбка", DARK, 21, 100, 0),
        new Move("Ночной кошмар", DARK, 36, 75, 0), new Move("Укус", NORMAL, 22, 95, 0)),
    ELEKTRO("elektro", "Электро", ELECTRIC, 105, 90,
        new Move("Искровой пинок", ELECTRIC, 27, 95, 0), new Move("Гром-прыжок", ELECTRIC, 36, 75, 0),
        new Move("Двойной удар", FIGHT, 26, 90, 0), new Move("Апперкот лапой", FIGHT, 31, 80, 0));

    public final String id, title;
    public final Element element;
    public final int hp, speed;
    public final List<Move> moves;
    /** Новая атака эволюции и форма, из которой она получается. */
    public final Move newMove;
    public final Species base;

    Species(String id, String title, Element element, int hp, int speed, Move... moves) {
        this.id = id; this.title = title; this.element = element;
        this.hp = hp; this.speed = speed; this.moves = List.of(moves);
        this.newMove = null; this.base = null;
    }

    Species(String id, String title, Species base, int hp, int speed, Move newMove) {
        this.id = id; this.title = title; this.element = base.element;
        this.hp = hp; this.speed = speed; this.moves = base.moves;
        this.newMove = newMove; this.base = base;
    }

    public Species evolution() {
        for (Species s : values()) if (s.base == this) return s;
        return null;
    }

    public double scale() { return this == FIREWOLF ? 1.7 : base == null ? 1.0 : 1.35; }
    public int evolveLevel() { return this == FIREROD ? 21 : 16; }
    public boolean rideable() { return this == FIREWOLF; }
    public Move secondMove() { return this == FIREWOLF ? new Move("Огненный кинжал", FIRE, 48, 80, 0) : null; }

    public Element secondary() {
        return switch (this) { case FITFOT -> WATER; case ELEKTRO -> FIGHT; default -> null; };
    }

    public String types() {
        return element.title() + (secondary() == null ? "" : " / " + secondary().title());
    }

    public double weakness(Element attack) {
        return attack.against(element) * (secondary() == null ? 1.0 : attack.against(secondary()));
    }

    public static Species byId(String id) {
        for (Species s : values()) if (s.id.equals(id)) return s;
        return FIREROD;
    }
}
