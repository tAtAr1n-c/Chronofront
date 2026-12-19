package ru.itis.chronofront.client;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.stage.Stage;
import ru.itis.chronofront.client.render.SpriteAnimation;
import ru.itis.chronofront.client.render.UnitSprites;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.common.Unit;
import ru.itis.chronofront.common.UnitState;
import ru.itis.chronofront.server.GameWorld;

import java.io.IOException;
import java.io.InputStream;


import static ru.itis.chronofront.common.GameConfig.*;


public class ClientApp extends Application {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 540;

    private static final int GROUND_Y = 460;
    private static final int SCALE = 2;

    private static final int CAMERA_SPEED = 600;

    private static final int HP_BAR_WIDTH = 30;
    private static final int HP_BAR_HEIGHT = 4;


    private static final int UNIT_HEIGHT = 46;
    private static final int HP_BAR_OFFSET = 6;


    private Image base;
    private Image redBase;

    private double cameraX;

    private boolean leftPressed;
    private boolean rightPressed;

    private UnitSprites blueHoplite;
    private UnitSprites redHoplite;

    private GameWorld gameWorld = new GameWorld();


    @Override
    public void start(Stage primaryStage) throws Exception {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);
        primaryStage.setTitle("Chronofront");
        primaryStage.setResizable(false);
        primaryStage.setScene(scene);
        primaryStage.show();

        GraphicsContext gc = canvas.getGraphicsContext2D();
        blueHoplite = new UnitSprites(loadImage("/sprites/antiquity/hoplite_blue.png"));
        redHoplite = new UnitSprites(loadImage("/sprites/antiquity/hoplite_red.png"));
        base = loadImage("/sprites/bases/antiquity_base_blue.png");
        redBase = loadImage("/sprites/bases/antiquity_base_red.png");
        gc.setImageSmoothing(false);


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
                renderScene(gc);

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

    private void renderScene(GraphicsContext gc) {
        drawScene(gc);
        gc.save();
        gc.translate(-cameraX, 0);
        drawMirrored(gc);
        gc.drawImage(base, 0, 0, 96, 96, BLUE_BASE_X, GROUND_Y - 93 * SCALE, 96 * SCALE, 96 * SCALE);

        for (Unit unit : gameWorld.getUnits()) {

            UnitSprites unitSprites = unit.getTeam() == Team.RED ? redHoplite : blueHoplite;
            SpriteAnimation spriteAnimation = unitSprites.get(unit.getState());
            spriteAnimation.draw(gc, unit.getStateTime(), unit.getX(), GROUND_Y, SCALE, unit.getTeam() == Team.RED);
            if(unit.getState() != UnitState.DEAD){
                gc.setFill(Color.web("#222"));
                gc.fillRect(unit.getX() - HP_BAR_WIDTH / 2, GROUND_Y - UNIT_HEIGHT * SCALE - HP_BAR_OFFSET, HP_BAR_WIDTH, HP_BAR_HEIGHT);
                if (unit.getTeam() == Team.RED) {
                    gc.setFill(Color.web("#FF0000"));
                } else {
                    gc.setFill(Color.web("#3B82F6"));
                }
                gc.fillRect(unit.getX() - HP_BAR_WIDTH / 2, GROUND_Y - UNIT_HEIGHT * SCALE - HP_BAR_OFFSET, HP_BAR_WIDTH * unit.getHp() / MAX_HP, HP_BAR_HEIGHT);
            }

        }

        gc.restore();
    }

    private void drawScene(GraphicsContext gc) {
        gc.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, new Stop(0, Color.web("#8fd0f2")), new Stop(1, Color.web("#e4f3f8"))));
        gc.fillRect(0, 0, WIDTH, GROUND_Y);
        gc.setFill(Color.web("#e2c48c"));
        gc.fillRect(0, GROUND_Y, WIDTH, HEIGHT - GROUND_Y);
        gc.setFill(Color.web("#c9a868"));
        gc.fillRect(0, GROUND_Y, WIDTH, 3);
    }

    private void drawMirrored(GraphicsContext gc) {
        gc.save();
        gc.translate(RED_BASE_X + 96 * SCALE, GROUND_Y - 93 * SCALE);
        gc.scale(-1, 1);
        gc.drawImage(redBase, 0, 0, 96, 96, 0, 0, 96 * SCALE, 96 * SCALE);
        gc.restore();
    }

    private Image loadImage(String path) {
        try (InputStream in = getClass().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Не найден ресурс: " + path);
            }
            return new Image(in);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить " + path, e);
        }
    }



}
