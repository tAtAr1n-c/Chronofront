package ru.itis.chronofront.client;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import ru.itis.chronofront.client.render.GameRenderer;
import ru.itis.chronofront.common.Base;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.common.UnitType;

import java.io.IOException;

import static ru.itis.chronofront.client.render.GameRenderer.HEIGHT;
import static ru.itis.chronofront.client.render.GameRenderer.WIDTH;
import static ru.itis.chronofront.common.GameConfig.BASE_HP;
import static ru.itis.chronofront.common.GameConfig.WORLD_WIDTH;

public class ClientApp extends Application implements ServerListener {

    private static final int CAMERA_SPEED = 600;

    private final Canvas canvas = new Canvas(WIDTH, HEIGHT);
    private final MenuPane menu = new MenuPane(this::createRoom, this::joinRoom);
    private final StackPane root = new StackPane(canvas, menu);
    private ChatPane chat;
    private HudPane hud;

    private ServerConnection connection;
    private Team team;
    private GameState state = GameState.builder()
            .blueBase(new Base(Team.BLUE, BASE_HP))
            .redBase(new Base(Team.RED, BASE_HP))
            .build();

    private double cameraX;
    private boolean leftPressed;
    private boolean rightPressed;

    @Override
    public void start(Stage primaryStage) {
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        canvas.widthProperty().bind(scene.widthProperty());
        canvas.heightProperty().bind(scene.heightProperty());
        primaryStage.setMinWidth(640);
        primaryStage.setMinHeight(360);
        primaryStage.setTitle("Chronofront");
        primaryStage.setScene(scene);
        primaryStage.show();

        scene.setOnKeyPressed(event -> {
            if(scene.getFocusOwner() instanceof TextField) return;
            if (event.getCode() == KeyCode.LEFT || event.getCode() == KeyCode.A) {
                leftPressed = true;
            }
            if (event.getCode() == KeyCode.RIGHT || event.getCode() == KeyCode.D) {
                rightPressed = true;
            }
            if (event.getCode() == KeyCode.F11) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
            }
        });

        scene.setOnKeyReleased(event -> {
            if (event.getCode() == KeyCode.LEFT || event.getCode() == KeyCode.A) {
                leftPressed = false;
            }
            if (event.getCode() == KeyCode.RIGHT || event.getCode() == KeyCode.D) {
                rightPressed = false;
            }
        });

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);
        GameRenderer renderer = new GameRenderer();

        AnimationTimer timer = new AnimationTimer() {

            long lastTime = 0;

            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                }
                double dt = (now - lastTime) / 1_000_000_000.0;
                lastTime = now;

                if (hud != null) {
                    moveCamera(dt);
                }
                renderer.render(gc, state.getUnits(), state.getBlueBase(), state.getRedBase(), cameraX);
            }
        };
        timer.start();
    }

    @Override
    public void stop() {
        disconnect();
    }

    private void moveCamera(double dt) {
        if (leftPressed) {
            cameraX -= CAMERA_SPEED * dt;
        }
        if (rightPressed) {
            cameraX += CAMERA_SPEED * dt;
        }
        cameraX = Math.max(0, Math.min(cameraX, WORLD_WIDTH - WIDTH));
    }

    private void createRoom() {
        try {
            connect();
            connection.createRoom();
        } catch (IOException e) {
            menu.showMessage("Нет связи с сервером");
        }
    }

    private void joinRoom() {
        if (menu.getCode().isEmpty()) {
            menu.showMessage("Введите код комнаты");
            return;
        }
        try {
            connect();
            connection.joinRoom(menu.getCode());
        } catch (IOException e) {
            menu.showMessage("Нет связи с сервером");
        }
    }

    private void buyUnit(UnitType type) {
        try {
            connection.buyUnit(type);
        } catch (IOException e) {
            showMenu("Связь с сервером потеряна");
        }
    }

    private void connect() throws IOException {
        disconnect();
        connection = new ServerConnection(menu.getHost());
        connection.start(this);
    }

    public void sendChat(String text){
        try{
            connection.sendChat(text);
        }catch (IOException e){
            showMenu("Связь с сервером потеряна");
        }
    }
    private void disconnect() {
        if (connection != null) {
            connection.close();
            connection = null;
        }
    }

    private void showMenu(String message) {
        disconnect();
        hud = null;
        menu.showMessage(message);
        root.getChildren().setAll(canvas, menu);
    }

    @Override
    public void onRoomCreated(String code) {
        Platform.runLater(() -> menu.showMessage("Код комнаты: " + code + "\nЖдём соперника..."));
    }

    @Override
    public void onGameStart(Team team) {
        Platform.runLater(() -> {
            this.team = team;
            cameraX = team == Team.BLUE ? 0 : WORLD_WIDTH - WIDTH;
            hud = new HudPane(team, this::buyUnit);
            chat = new ChatPane(this::sendChat);
            StackPane.setAlignment(chat, Pos.TOP_RIGHT);
            root.getChildren().setAll(canvas, hud, chat);
        });
    }

    @Override
    public void onSnapshot(GameState state) {
        Platform.runLater(() -> {
            this.state = state;
            if (hud != null) {
                hud.update(state.getPlayer());
            }
        });
    }

    @Override
    public void onRejected(String reason) {
        Platform.runLater(() -> menu.showMessage(reason));
    }

    @Override
    public void onGameOver(Team winner) {
        Platform.runLater(() -> showMenu(winner == team ? "Победа!" : "Поражение"));
    }

    @Override
    public void onChat(String text) {
        Platform.runLater(() -> chat.addMessage("Соперник: " + text));
    }

    @Override
    public void onDisconnected() {
        Platform.runLater(() -> {
            if (connection != null) {
                showMenu("Связь с сервером потеряна");
            }
        });
    }
}
