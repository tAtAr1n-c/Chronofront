package ru.itis.chronofront.client;

import ru.itis.chronofront.common.Team;

public interface ServerListener {

    public void onRoomCreated(String code);
    public void onGameStart(Team team);
    public void onSnapshot(GameState state);
    public void onRejected(String reason);
    public void onGameOver(Team winner);
    public void onChat(String text);
    public void onDisconnected();



}
