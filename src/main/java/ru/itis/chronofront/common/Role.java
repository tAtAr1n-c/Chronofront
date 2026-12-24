package ru.itis.chronofront.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Role {
    INFANTRY(120, 20, 50, 40, 0.8, 50, 1.0),
    SHOOTER(60, 15, 55, 220, 1.0, 70, 1.5),
    STRIKER(90, 14, 95, 160, 0.8, 110, 2.0),
    VEHICLE(220, 35, 75, 45, 1.2, 160, 3.0);

    private final int hp;
    private final int damage;
    private final int speed;
    private final int attackRange;
    private final double attackCooldown;
    private final int cost;
    private final double buildTime;

}
