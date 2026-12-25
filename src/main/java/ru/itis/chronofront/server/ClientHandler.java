package ru.itis.chronofront.server;

import lombok.Synchronized;
import ru.itis.chronofront.common.MessageType;
import ru.itis.chronofront.common.Team;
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
                    room.getBluePlayer().sendGameStart(Team.BLUE);
                    sendGameStart(Team.RED);
                }
            }
            case BUY_UNIT -> {
                UnitType unitType = UnitType.values()[in.readByte()];
                System.out.println("Купить " + unitType);
            }
            case CHAT -> {
                String text = in.readUTF();
                System.out.println("Чат: " + text);
            }
            default -> throw new IOException("Клиент не может прислать " + type);
        }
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
    private void sendRejected(String reason) throws IOException {
        out.writeByte(MessageType.REJECTED.ordinal());
        out.writeUTF(reason);
        out.flush();
    }

    private void close() {
        try {
            if(room != null){
                roomManager.removeRoom(room);
            }
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
