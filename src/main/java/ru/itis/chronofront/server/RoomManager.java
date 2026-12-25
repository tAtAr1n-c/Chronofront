package ru.itis.chronofront.server;

import lombok.Synchronized;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class RoomManager {

    private Map<String, Room> rooms = new HashMap<>();
    private Random random = new Random();

    @Synchronized
    public Room createRoom(ClientHandler player){
        String roomCode = String.format("%04d", random.nextInt(10000));
        while(rooms.containsKey(roomCode)){
            roomCode = String.format("%04d", random.nextInt(10000));
        }
        Room room = new Room(roomCode,player);
        rooms.put(roomCode,room);
        return room;
    }
    @Synchronized
    public Room joinRoom(String code, ClientHandler player){
        Room room = rooms.get(code);
        if(room == null || room.isFull()) return null;
        else {
            room.setRedPlayer(player);
            return room;
        }
    }

    @Synchronized
    public void removeRoom(Room room){
        rooms.remove(room.getCode());
    }

}
