package ru.itis.chronofront.common;

public final class GameConfig {

    public static final int WORLD_WIDTH = 1920;

    public static final int BLUE_BASE_X = 10;

    public static final int BASE_WIDTH = 192;

    public static final int RED_BASE_X = WORLD_WIDTH - 10 - BASE_WIDTH;

    public static final int START_X = BLUE_BASE_X + BASE_WIDTH;

    public static final int SPACING = 30;
    public static final double CORPSE_TIME = 1.5;

    public static final int BASE_HP = 1000;

    public static final int START_GOLD = 200;
    public static final int GOLD_PER_SECOND = 4;
    public static final double KILL_REWARD = 0.6;

    public static final int MAX_QUEUE = 5;

    public static final int PORT = 5555;





    private GameConfig() {}
}
