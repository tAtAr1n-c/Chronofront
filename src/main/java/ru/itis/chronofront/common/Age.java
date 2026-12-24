package ru.itis.chronofront.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Age {
    ANTIQUITY("antiquity", 0, 0, 1.0, 1.0),
    GUNPOWDER("gunpowder", 1000, 500, 1.7, 1.5),
    INDUSTRIAL("industrial", 3000, 1200, 2.9, 2.2),
    FUTURE("future", 7000, 2500, 4.9, 3.3);

    private final String folder;
    private final int xpRequired;
    private final int goldCost;
    private final double powerMultiplier;
    private final double costMultiplier;
}
