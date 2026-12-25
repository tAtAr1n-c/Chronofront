package ru.itis.chronofront.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import static ru.itis.chronofront.common.GameConfig.*;
public class GameServer {

    private ServerSocket serverSocket;
    private RoomManager roomManager = new RoomManager();

    public GameServer(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;

    }

    public void startServer(){
        try{
            while(!serverSocket.isClosed()){
                Socket socket = serverSocket.accept();
                System.out.println("New client connected");
                ClientHandler clientHandler = new ClientHandler(socket, roomManager);
                Thread thread = new Thread(clientHandler);
                thread.start();
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        GameServer gameServer = new GameServer(serverSocket);
        gameServer.startServer();

    }
}
