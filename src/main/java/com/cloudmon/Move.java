package com.cloudmon;

/** power = урон, heal = лечение себя, accuracy = шанс попадания в %. */
public record Move(String name, Element element, int power, int accuracy, int heal) {}
