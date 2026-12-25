package ru.itis.chronofront.server;


import lombok.Getter;
import ru.itis.chronofront.common.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import ru.itis.chronofront.common.UnitType;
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
    @Getter
    private Player redPlayer = new Player(Team.RED, START_GOLD, 0, 0);
    @Getter
    private Player bluePlayer = new Player(Team.BLUE, START_GOLD, 0, 0);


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

    public boolean buyUnit(Team team, UnitType type){
        Player player = team == Team.BLUE ? bluePlayer : redPlayer;
        if(player.getGold() < type.getCost() || player.getQueue().size() >= MAX_QUEUE) return false;
        player.setGold(player.getGold() - type.getCost());
        if(player.getQueue().isEmpty()){
            player.setBuildTimer(type.getRole().getBuildTime());
        }
        player.getQueue().add(type);
        return true;
    }


    public void updateQueue(Player player, double dt){
        if(player.getQueue().isEmpty()) return;
        else player.setBuildTimer(player.getBuildTimer() - dt);
        if(player.getBuildTimer() <= 0){
            spawnUnit(player.getTeam(), player.getQueue().poll());
            if(player.getQueue().peek() != null){
                player.setBuildTimer(player.getQueue().peek().getRole().getBuildTime());
            }
        }

    }
    public void update(double dt){
        if(winner != null){return;}
        redPlayer.setGold(redPlayer.getGold() + GOLD_PER_SECOND * dt);
        updateQueue(redPlayer, dt);
        bluePlayer.setGold(bluePlayer.getGold() + GOLD_PER_SECOND * dt);
        updateQueue(bluePlayer, dt);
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
            if (unit.getHp() <= 0 && unit.getState() != UnitState.DEAD) {
                Player unitWinner = unit.getTeam() == Team.BLUE ? redPlayer : bluePlayer;
                unit.setState(UnitState.DEAD);
                unitWinner.setGold(unitWinner.getGold() + unit.getType().getCost() * KILL_REWARD);
                unitWinner.setXp(unitWinner.getXp() + unit.getType().getCost());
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
