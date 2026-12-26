package ru.itis.chronofront.client;

import lombok.Synchronized;
import ru.itis.chronofront.common.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import static ru.itis.chronofront.common.GameConfig.PORT;

public class ServerConnection {
    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    private ServerListener listener;
    private volatile boolean closed;


    public ServerConnection(String host) throws IOException {
        this.socket = new Socket();
        this.socket.connect(new InetSocketAddress(host, PORT), 3000);
        this.in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        this.out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
    }


    public void start(ServerListener listener) {
        this.listener = listener;
        new Thread(this::readLoop).start();
    }

    public void close() {
        closed = true;
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void readLoop(){
        try {
            while (true) {
                MessageType type = MessageType.values()[in.readByte()];
                switch (type) {
                    case ROOM_CREATED -> listener.onRoomCreated(in.readUTF());
                    case GAME_START -> listener.onGameStart(Team.values()[in.readByte()]);
                    case SNAPSHOT -> listener.onSnapshot(readSnapshot());
                    case REJECTED -> listener.onRejected(in.readUTF());
                    case GAME_OVER -> listener.onGameOver(Team.values()[in.readByte()]);
                    case CHAT -> listener.onChat(in.readUTF());
                    default -> throw new IOException("Сервер не может прислать " + type);
                }
            }
        } catch (IOException e) {
            if (!closed) {
                listener.onDisconnected();
            }
        }
    }

    private GameState readSnapshot() throws IOException{
        int blueHp = in.readInt();
        int redHp = in.readInt();
        int gold = in.readInt();
        int xp = in.readInt();
        double buildTimer = in.readDouble();
        Player player = Player.builder().gold(gold).xp(xp).buildTimer(buildTimer).build();
        int queueSize = in.readByte();
        for(int i = 0;  i < queueSize; i++){
            UnitType type = UnitType.values()[in.readByte()];
            player.getQueue().add(type);
        }
        int unitCount = in.readInt();
        List<Unit> units = new ArrayList<>();
        for(int i = 0;  i < unitCount; i++){
            units.add(Unit.builder()
                    .id(in.readLong())
                    .team(Team.values()[in.readByte()])
                    .type(UnitType.values()[in.readByte()])
                    .x(in.readDouble())
                    .hp(in.readInt())
                    .state(UnitState.values()[in.readByte()])
                    .stateTime(in.readDouble())
                    .build());
        }
        return GameState.builder()
                .blueBase(new Base(Team.BLUE, blueHp))
                .redBase(new Base(Team.RED, redHp))
                .player(player)
                .units(units)
                .build();
    }


    
    @Synchronized
    public void createRoom() throws IOException {
        out.writeByte(MessageType.CREATE_ROOM.ordinal());
        out.flush();
    }
    @Synchronized
    public void joinRoom(String code) throws IOException{
        out.writeByte(MessageType.JOIN_ROOM.ordinal());
        out.writeUTF(code);
        out.flush();
    }
    @Synchronized
    public void buyUnit(UnitType type) throws IOException {
        out.writeByte(MessageType.BUY_UNIT.ordinal());
        out.writeByte(type.ordinal());
        out.flush();
    }
    @Synchronized
    public void sendChat(String text) throws IOException {
        out.writeByte(MessageType.CHAT.ordinal());
        out.writeUTF(text);
        out.flush();
    }
}
