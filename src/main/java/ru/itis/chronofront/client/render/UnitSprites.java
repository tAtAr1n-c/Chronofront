package ru.itis.chronofront.client.render;

import javafx.scene.image.Image;
import ru.itis.chronofront.common.UnitState;

public class UnitSprites {
    private final SpriteAnimation walk;
    private final SpriteAnimation attack;
    private final SpriteAnimation death;

    public UnitSprites(Image sheet){
        walk = new SpriteAnimation(sheet, 48, 48, 0, 4, 8, true, 24, 46);
        attack = new SpriteAnimation(sheet, 48, 48, 1, 3, 6, true, 24, 46);
        death = new SpriteAnimation(sheet, 48, 48, 2, 3, 5, false, 24, 46);
    }

    public SpriteAnimation get(UnitState state){
        return switch(state){
            case WALK -> walk;
            case ATTACK -> attack;
            case DEAD -> death;
        };
    }
}