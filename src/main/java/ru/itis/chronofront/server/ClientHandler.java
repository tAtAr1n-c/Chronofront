package ru.itis.chronofront.server;

import lombok.Synchronized;
import ru.itis.chronofront.common.MessageType;
import ru.itis.chronofront.common.Player;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.common.Unit;
import ru.itis.chronofront.common.UnitType;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    private final RoomManager roomManager;
    private Room room;

    private Team team;

    public ClientHandler(Socket socket, RoomManager roomManager) {
        this.socket = socket;
        this.roomManager = roomManager;
    }

    @Override
    public void run() {
        try {
            in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            while (true) {
                MessageType type = MessageType.values()[in.readByte()];
                handleMessage(type);
            }
        } catch (IOException e) {
            System.out.println("Клиент отключился");
        } finally {
            close();
        }
    }

    private void handleMessage(MessageType type) throws IOException {
        switch (type) {
            case CREATE_ROOM -> {
                if(room != null){
                    sendRejected("Вы уже в комнате");
                    return;
                }
                room = roomManager.createRoom(this);
                team = Team.BLUE;
                sendRoomCreated(room.getCode());
            }
            case JOIN_ROOM -> {
                String code = in.readUTF();
                if(room != null){
                    sendRejected("Вы уже в комнате");
                    return;
                }
                Room joined = roomManager.joinRoom(code, this);
                if(joined == null){
                    sendRejected("Комната не найдена или уже заполнена");
                }else{
                    room = joined;
                    team = Team.RED;
                    room.getBluePlayer().sendGameStart(Team.BLUE);
                    sendGameStart(Team.RED);
                    room.start();
                }
            }
            case BUY_UNIT -> {
                UnitType unitType = UnitType.values()[in.readByte()];
                if(room == null || !room.isFull()){
                    sendRejected("Бой ещё не начался");
                    return;
                }
                if(!room.buyUnit(team, unitType)){
                    sendRejected("Не хватает золота или очередь заполнена");
                }
            }
            case CHAT -> {
                String text = in.readUTF();
                if(room != null && room.isFull()){
                    room.sendChat(team, text);
                }
            }
            default -> throw new IOException("Клиент не может прислать " + type);
        }
    }

    @Synchronized
    public void sendSnapshot(GameWorld gameWorld) throws IOException {
        Player player = team == Team.BLUE ? gameWorld.getBluePlayer() : gameWorld.getRedPlayer();
        out.writeByte(MessageType.SNAPSHOT.ordinal());
        out.writeInt(gameWorld.getBlueBase().getHp());
        out.writeInt(gameWorld.getRedBase().getHp());
        out.writeInt((int) player.getGold());
        out.writeInt(player.getXp());
        out.writeDouble(player.getBuildTimer());
        out.writeByte(player.getQueue().size());
        for (UnitType type : player.getQueue()) {
            out.writeByte(type.ordinal());
        }
        out.writeInt(gameWorld.getUnits().size());
        for (Unit unit : gameWorld.getUnits()) {
            out.writeLong(unit.getId());
            out.writeByte(unit.getTeam().ordinal());
            out.writeByte(unit.getType().ordinal());
            out.writeDouble(unit.getX());
            out.writeInt(unit.getHp());
            out.writeByte(unit.getState().ordinal());
            out.writeDouble(unit.getStateTime());
        }
        out.flush();
    }


    @Synchronized
    private void sendRoomCreated(String code) throws IOException {
        out.writeByte(MessageType.ROOM_CREATED.ordinal());
        out.writeUTF(code);
        out.flush();
    }

    @Synchronized
    private void sendGameStart(Team team) throws IOException {
        out.writeByte(MessageType.GAME_START.ordinal());
        out.writeByte(team.ordinal());
        out.flush();
    }

    @Synchronized
    public void sendGameEnd(Team team) throws IOException {
        out.writeByte(MessageType.GAME_OVER.ordinal());
        out.writeByte(team.ordinal());
        out.flush();
    }

    @Synchronized
    private void sendRejected(String reason) throws IOException {
        out.writeByte(MessageType.REJECTED.ordinal());
        out.writeUTF(reason);
        out.flush();
    }

    @Synchronized
    public void sendChat(String message) throws IOException {
        out.writeByte(MessageType.CHAT.ordinal());
        out.writeUTF(message);
        out.flush();
    }

    private void close() {
        try {
            if(room != null){
                roomManager.removeRoom(room);
                room.playerLeft(team);
            }
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
