package ru.itis.chronofront.client;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import ru.itis.chronofront.client.render.GameRenderer;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.server.GameWorld;

import static ru.itis.chronofront.client.render.GameRenderer.HEIGHT;
import static ru.itis.chronofront.client.render.GameRenderer.WIDTH;
import static ru.itis.chronofront.common.GameConfig.WORLD_WIDTH;

public class ClientApp extends Application {

    private static final int CAMERA_SPEED = 600;

    private double cameraX;

    private boolean leftPressed;
    private boolean rightPressed;

    private GameWorld gameWorld = new GameWorld();
    private GameRenderer renderer;

    @Override
    public void start(Stage primaryStage) throws Exception {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);
        canvas.widthProperty().bind(scene.widthProperty());
        canvas.heightProperty().bind(scene.heightProperty());
        primaryStage.setMinWidth(640);
        primaryStage.setMinHeight(360);
        primaryStage.setTitle("Chronofront");

        primaryStage.setScene(scene);
        primaryStage.show();

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);
        renderer = new GameRenderer();

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.LEFT || event.getCode() == KeyCode.A) {
                leftPressed = true;
            }
            if (event.getCode() == KeyCode.RIGHT || event.getCode() == KeyCode.D) {
                rightPressed = true;
            }
            if (event.getCode() == KeyCode.DIGIT1) {
                gameWorld.spawnUnit(Team.BLUE);
            }
            if (event.getCode() == KeyCode.DIGIT2) {
                gameWorld.spawnUnit(Team.RED);
            }
            if(event.getCode() == KeyCode.F11){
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

        AnimationTimer timer = new AnimationTimer() {

            long lastTime = 0;

            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                }
                double dt = (now - lastTime) / 1_000_000_000.0;
                lastTime = now;

                update(dt);
                renderer.render(gc, gameWorld.getUnits(), cameraX);
            }
        };
        timer.start();
    }

    private void update(double dt) {
        if (leftPressed) {
            cameraX -= CAMERA_SPEED * dt;
        }
        if (rightPressed) {
            cameraX += CAMERA_SPEED * dt;
        }
        if (cameraX < 0) {
            cameraX = 0;
        }
        if (cameraX > WORLD_WIDTH - WIDTH) {
            cameraX = WORLD_WIDTH - WIDTH;
        }
        gameWorld.update(dt);
    }
}
