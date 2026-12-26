package ru.itis.chronofront.client;

import lombok.*;
import ru.itis.chronofront.common.Base;
import ru.itis.chronofront.common.Player;
import ru.itis.chronofront.common.Unit;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class GameState {
    private Base blueBase;
    private Base redBase;
    private Player player;
    @Builder.Default
    private List<Unit> units = new ArrayList<>();

}
