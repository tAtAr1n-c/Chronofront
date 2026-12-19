package ru.itis.chronofront.common;

public enum Team {
    BLUE(1),
    RED(-1);


    private final int direction;

    Team(int direction) {
        this.direction = direction;
    }

    public int getDirection() {
        return direction;
    }
}
