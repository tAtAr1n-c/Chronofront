package ru.itis.chronofront.common;

public final class GameConfig {

    public static final int WORLD_WIDTH = 1920;

    public static final int BLUE_BASE_X = 10;

    public static final int BASE_WIDTH = 192;

    public static final int RED_BASE_X = WORLD_WIDTH - 10 - BASE_WIDTH;

    public static final int START_X = BLUE_BASE_X + BASE_WIDTH;

    public static final int SPEED = 60;
    public static final int ATTACK_RANGE = 40;
    public static final int SPACING = 30;
    public static final int DAMAGE = 20;
    public static final double ATTACK_COOLDOWN = 0.5;
    public static final double CORPSE_TIME = 1.5;

    public static final int MAX_HP = 100;



    private GameConfig() {}
}
