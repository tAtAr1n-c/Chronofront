package ru.itis.chronofront.server;

import ru.itis.chronofront.common.MessageType;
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

    public ClientHandler(Socket socket) {
        this.socket = socket;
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
            case CREATE_ROOM -> System.out.println("Создать комнату");
            case JOIN_ROOM -> {
                String code = in.readUTF();
                System.out.println("Войти в комнату " + code);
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

    private void close() {
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
