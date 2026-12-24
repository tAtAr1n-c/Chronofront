package ru.itis.chronofront.common;


import lombok.*;


@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Unit {

    private long id;
    private Team team;
    private UnitType type;
    private double x;
    private int hp;
    private UnitState state;
    private double stateTime;
    private double attackTimer;


    public void setState(UnitState state) {
        if(this.state == state) return;
        this.state = state;
        stateTime = 0;
    }

}
