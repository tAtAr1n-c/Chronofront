package ru.itis.chronofront.server;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Room {
    private String code;
    private ClientHandler bluePlayer;
    @Setter
    private ClientHandler redPlayer;

    public Room(String code, ClientHandler bluePlayer) {
        this.code = code;
        this.bluePlayer = bluePlayer;
    }

    public boolean isFull(){
        return redPlayer != null;

    }
}
