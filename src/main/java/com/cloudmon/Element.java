package com.cloudmon;

public enum Element {
    NORMAL, FIRE, WATER, GRASS, ELECTRIC;

    /** Множитель урона атаки этого типа по цели. */
    public double against(Element target) {
        if (this == NORMAL) return 1.0;
        if ((this == FIRE && target == GRASS) || (this == WATER && target == FIRE)
                || (this == GRASS && target == WATER) || (this == ELECTRIC && target == WATER)) return 1.5;
        if (this == target || (this == FIRE && target == WATER) || (this == WATER && target == GRASS)
                || (this == GRASS && target == FIRE) || (this == ELECTRIC && target == GRASS)) return 0.6;
        return 1.0;
    }
}
