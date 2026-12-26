package ru.itis.chronofront.server;

import lombok.Getter;
import lombok.Setter;
import lombok.Synchronized;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.common.UnitType;

import java.io.IOException;

@Getter
public class Room {
    private String code;
    private ClientHandler bluePlayer;
    @Setter
    private ClientHandler redPlayer;
    private GameWorld gameWorld = new GameWorld();
    private volatile boolean running;

    public Room(String code, ClientHandler bluePlayer) {
        this.code = code;
        this.bluePlayer = bluePlayer;
    }

    public boolean isFull(){
        return redPlayer != null;

    }

    public void start(){
        running = true;
        new Thread(this::gameLoop).start();
    }

    public void stop(){
        running = false;
    }

    private void gameLoop(){
        long lastTime = System.nanoTime();
        while(running){
            long now = System.nanoTime();
            double dt = (now - lastTime) / 1_000_000_000.0;
            lastTime = now;
            tick(dt);
            try {
                Thread.sleep(33);
            } catch (InterruptedException e) {
                stop();
            }
        }
    }
    @Synchronized
    private void tick(double dt){
        if(!running) return;
        gameWorld.update(dt);
        try {
            bluePlayer.sendSnapshot(gameWorld);
            redPlayer.sendSnapshot(gameWorld);
            Team winner = gameWorld.getWinner();
            if(winner != null){
                bluePlayer.sendGameEnd(winner);
                redPlayer.sendGameEnd(winner);
                stop();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @Synchronized
    public boolean buyUnit(Team team, UnitType type){
        return gameWorld.buyUnit(team, type);
    }

    @Synchronized
    public void sendChat(Team team, String message){
        ClientHandler opponent = team == Team.BLUE ? redPlayer : bluePlayer;
        try{
            opponent.sendChat(message);
        }catch(IOException e){
            e.printStackTrace();
        }


    }
    @Synchronized
    public void playerLeft(Team team){
        if(!running) return;
        stop();
        ClientHandler opponent = team == Team.BLUE ? redPlayer : bluePlayer;
        Team winner = team == Team.BLUE ? Team.RED : Team.BLUE;
        try {
            opponent.sendGameEnd(winner);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
