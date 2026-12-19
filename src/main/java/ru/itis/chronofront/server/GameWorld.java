package ru.itis.chronofront.server;


import lombok.Getter;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.common.Unit;
import ru.itis.chronofront.common.UnitState;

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



    public void spawnUnit(Team team){
        int x = team == Team.BLUE ? START_X : RED_BASE_X;
        units.add(Unit.builder()
                .id(nextUnitId++)
                .team(team)
                .x(x)
                .hp(MAX_HP)
                .attackTimer(random.nextDouble() * ATTACK_COOLDOWN)
                .state(UnitState.WALK)
                .stateTime(0)
                .build());
    }
    public void update(double dt){
        for (Unit unit : units) {
            unit.setStateTime(unit.getStateTime() + dt);
            if (unit.getState() == UnitState.DEAD) continue;
            Unit enemyTarget = findEnemyAhead(unit).orElse(null);
            if (enemyTarget != null && Math.abs(unit.getX() - enemyTarget.getX()) <= ATTACK_RANGE) {
                unit.setState(UnitState.ATTACK);
                unit.setAttackTimer(unit.getAttackTimer() - dt);
                if (unit.getAttackTimer() <= 0) {
                    enemyTarget.setHp(enemyTarget.getHp() - DAMAGE);
                    unit.setAttackTimer(ATTACK_COOLDOWN);
                }
            } else {
                unit.setState(UnitState.WALK);
                Unit ally = findAllyAhead(unit).orElse(null);
                if (ally == null || Math.abs(unit.getX() - ally.getX()) > SPACING) {
                    unit.setX(unit.getX() + SPEED * unit.getTeam().getDirection() * dt);
                }
            }
        }
        for (Unit unit : units) {
            if (unit.getHp() <= 0) {
                unit.setState(UnitState.DEAD);
            }
        }
        units.removeIf(unit ->
                (unit.getTeam() == Team.RED && unit.getX() < START_X) ||
                        (unit.getTeam() == Team.BLUE && unit.getX() > RED_BASE_X) ||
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
