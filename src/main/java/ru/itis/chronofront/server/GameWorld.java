package ru.itis.chronofront.server;


import lombok.Getter;
import ru.itis.chronofront.common.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static ru.itis.chronofront.common.GameConfig.*;

public class GameWorld {
    private Random random = new Random();
    @Getter
    private List<Unit> units = new ArrayList<>();
    private long nextUnitId = 1;
    @Getter
    private Base redBase = new Base(Team.RED, BASE_HP);
    @Getter
    private Base blueBase = new Base(Team.BLUE, BASE_HP);
    @Getter
    private Team winner = null;



    public void spawnUnit(Team team, UnitType type){
        int x = team == Team.BLUE ? START_X : RED_BASE_X;
        units.add(Unit.builder()
                .id(nextUnitId++)
                .team(team)
                .type(type)
                .x(x)
                .hp(type.getHp())
                .attackTimer(random.nextDouble() * type.getRole().getAttackCooldown())
                .state(UnitState.WALK)
                .stateTime(0)
                .build());
    }
    public void update(double dt){
        if(winner != null){return;}
        for (Unit unit : units) {
            unit.setStateTime(unit.getStateTime() + dt);
            if (unit.getState() == UnitState.DEAD) continue;
            Unit enemyTarget = findEnemyAhead(unit).orElse(null);
            Base enemyBase = unit.getTeam() == Team.BLUE ? redBase : blueBase;
            int enemyBaseX = unit.getTeam() == Team.BLUE ? RED_BASE_X : START_X;
            if (enemyTarget != null && Math.abs(unit.getX() - enemyTarget.getX()) <= unit.getType().getRole().getAttackRange()) {
                unit.setState(UnitState.ATTACK);
                unit.setAttackTimer(unit.getAttackTimer() - dt);
                if (unit.getAttackTimer() <= 0) {
                    enemyTarget.setHp(enemyTarget.getHp() - unit.getType().getDamage());
                    unit.setAttackTimer(unit.getType().getRole().getAttackCooldown());
                }
            } else if (Math.abs(unit.getX() - enemyBaseX) <= unit.getType().getRole().getAttackRange()) {
                unit.setState(UnitState.ATTACK);
                unit.setAttackTimer(unit.getAttackTimer() - dt);
                if (unit.getAttackTimer() <= 0) {
                    enemyBase.setHp(enemyBase.getHp() - unit.getType().getDamage());
                    unit.setAttackTimer(unit.getType().getRole().getAttackCooldown());
                }
            } else {
                unit.setState(UnitState.WALK);
                Unit ally = findAllyAhead(unit).orElse(null);
                if (ally == null || Math.abs(unit.getX() - ally.getX()) > SPACING) {
                    unit.setX(unit.getX() + unit.getType().getRole().getSpeed() * unit.getTeam().getDirection() * dt);
                }
            }
        }
        for (Unit unit : units) {
            if (unit.getHp() <= 0) {
                unit.setState(UnitState.DEAD);
            }
        }
        if(redBase.getHp() <= 0) {winner = Team.BLUE;}
        if(blueBase.getHp() <= 0) {winner = Team.RED;}

        units.removeIf(unit ->
                        (unit.getState() == UnitState.DEAD && unit.getStateTime() > CORPSE_TIME)
        );
    }
    private Optional<Unit> findEnemyAhead(Unit unit) {
        Unit resultUnit = null;
        for (Unit other : units) {
            if (unit.getTeam() == other.getTeam() || unit == other || other.getState() == UnitState.DEAD || ((other.getX() - unit.getX()) * unit.getTeam().getDirection() <= 0)) {
                continue;
            }

            if (resultUnit == null || Math.abs(unit.getX() - other.getX()) <= Math.abs(unit.getX() - resultUnit.getX())) {
                resultUnit = other;
            }
        }
        return Optional.ofNullable(resultUnit);
    }

    private Optional<Unit> findAllyAhead(Unit unit) {
        Unit resultUnit = null;
        for (Unit other : units) {
            if (unit.getTeam() != other.getTeam() || unit == other || other.getState() == UnitState.DEAD || ((other.getX() - unit.getX()) * unit.getTeam().getDirection() <= 0)) {
                continue;
            }
            if (resultUnit == null || Math.abs(unit.getX() - other.getX()) < Math.abs(unit.getX() - resultUnit.getX())) {
                resultUnit = other;
            }
        }
        return Optional.ofNullable(resultUnit);
    }

}
