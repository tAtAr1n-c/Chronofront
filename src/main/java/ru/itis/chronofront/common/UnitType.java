package ru.itis.chronofront.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UnitType {
    HOPLITE(Age.ANTIQUITY, Role.INFANTRY, "hoplite", "Гоплит"),
    ARCHER(Age.ANTIQUITY, Role.SHOOTER, "archer", "Лучник"),
    HORSE_ARCHER(Age.ANTIQUITY, Role.STRIKER, "horse_archer", "Конный лучник"),
    CHARIOT(Age.ANTIQUITY, Role.VEHICLE, "chariot", "Колесница"),

    PIKEMAN(Age.GUNPOWDER, Role.INFANTRY, "pikeman", "Пикинёр"),
    MUSKETEER(Age.GUNPOWDER, Role.SHOOTER, "musketeer", "Мушкетёр"),
    GRENADIER(Age.GUNPOWDER, Role.STRIKER, "grenadier", "Гренадер"),
    CANNON(Age.GUNPOWDER, Role.VEHICLE, "cannon", "Полевая пушка"),

    STORMTROOPER(Age.INDUSTRIAL, Role.INFANTRY, "stormtrooper", "Штурмовик"),
    RIFLEMAN(Age.INDUSTRIAL, Role.SHOOTER, "rifleman", "Стрелок"),
    FLAMETHROWER(Age.INDUSTRIAL, Role.STRIKER, "flamethrower", "Огнемётчик"),
    ARMORED_CAR(Age.INDUSTRIAL, Role.VEHICLE, "armored_car", "Броневик"),

    EXO(Age.FUTURE, Role.INFANTRY, "exo", "Экзобоец"),
    PLASMA_TROOPER(Age.FUTURE, Role.SHOOTER, "plasma_trooper", "Плазмострелок"),
    JET_TROOPER(Age.FUTURE, Role.STRIKER, "jet_trooper", "Реактивный штурмовик"),
    WALKER(Age.FUTURE, Role.VEHICLE, "walker", "Шагоход");

    private final Age age;
    private final Role role;
    private final String sprite;
    private final String title;

    public int getHp() {
        return (int) Math.round(role.getHp() * age.getPowerMultiplier());
    }

    public int getDamage() {
        return (int) Math.round(role.getDamage() * age.getPowerMultiplier());
    }

    public int getCost() {
        return (int) Math.round(role.getCost() * age.getCostMultiplier() / 5) * 5;
    }
}
