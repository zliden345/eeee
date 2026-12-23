package com.cloudmon;

public enum Element {
    NORMAL, FIRE, WATER, GRASS, ELECTRIC, ICE, ROCK;

    /** Множитель урона атаки этого типа по цели. */
    public double against(Element target) {
        if (this == NORMAL) return 1.0;
        if ((this == ICE && target == GRASS) || (this == ROCK && (target == FIRE || target == ICE || target == ELECTRIC))
                || (this == FIRE && target == ICE) || ((this == WATER || this == GRASS) && target == ROCK)) return 1.5;
        if ((this == ICE && (target == FIRE || target == WATER)) || (this == ROCK && target == GRASS)
                || (this == FIRE && target == ROCK) || (this == ELECTRIC && target == ROCK)) return 0.6;
        if ((this == FIRE && target == GRASS) || (this == WATER && target == FIRE)
                || (this == GRASS && target == WATER) || (this == ELECTRIC && target == WATER)) return 1.5;
        if (this == target || (this == FIRE && target == WATER) || (this == WATER && target == GRASS)
                || (this == GRASS && target == FIRE) || (this == ELECTRIC && target == GRASS)) return 0.6;
        return 1.0;
    }
}
