package ru.itis.chronofront.common;


import lombok.*;

import java.util.ArrayDeque;
import java.util.Queue;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class Player {
    private Team team;
    private double gold;
    private int xp;
    private double buildTimer;
    private final Queue<UnitType> queue = new ArrayDeque<>();



}
