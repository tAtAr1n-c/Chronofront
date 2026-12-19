package ru.itis.chronofront.client.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.common.Unit;
import ru.itis.chronofront.common.UnitState;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static ru.itis.chronofront.common.GameConfig.*;

public class GameRenderer {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 540;

    private static final int GROUND_Y = 460;
    private static final int SCALE = 2;

    private static final int HP_BAR_WIDTH = 30;
    private static final int HP_BAR_HEIGHT = 4;
    private static final int UNIT_HEIGHT = 46;
    private static final int HP_BAR_OFFSET = 6;

    private final Image base;
    private final Image redBase;

    private final UnitSprites blueHoplite;
    private final UnitSprites redHoplite;

    public GameRenderer() {
        blueHoplite = new UnitSprites(loadImage("/sprites/antiquity/hoplite_blue.png"));
        redHoplite = new UnitSprites(loadImage("/sprites/antiquity/hoplite_red.png"));
        base = loadImage("/sprites/bases/antiquity_base_blue.png");
        redBase = loadImage("/sprites/bases/antiquity_base_red.png");
    }

    public void render(GraphicsContext gc, List<Unit> units, double cameraX) {
        double width = gc.getCanvas().getWidth();
        double height = gc.getCanvas().getHeight();
        double k = Math.min(width / WIDTH, height / HEIGHT);
        double offsetX = (width - WIDTH * k) / 2;
        double offsetY = (height - HEIGHT * k) / 2;

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, width, height);

        gc.save();
        gc.translate(offsetX, offsetY);
        gc.scale(k, k);
        gc.beginPath();
        gc.rect(0, 0, WIDTH, HEIGHT);
        gc.clip();

        drawScene(gc);
        gc.translate(-cameraX, 0);
        drawMirrored(gc);
        gc.drawImage(base, 0, 0, 96, 96, BLUE_BASE_X, GROUND_Y - 93 * SCALE, 96 * SCALE, 96 * SCALE);

        for (Unit unit : units) {
            UnitSprites unitSprites = unit.getTeam() == Team.RED ? redHoplite : blueHoplite;
            SpriteAnimation spriteAnimation = unitSprites.get(unit.getState());
            spriteAnimation.draw(gc, unit.getStateTime(), unit.getX(), GROUND_Y, SCALE, unit.getTeam() == Team.RED);
            if (unit.getState() != UnitState.DEAD) {
                drawHpBar(gc, unit);
            }
        }

        gc.restore();
    }

    private void drawHpBar(GraphicsContext gc, Unit unit) {
        double barX = unit.getX() - HP_BAR_WIDTH / 2;
        double barY = GROUND_Y - UNIT_HEIGHT * SCALE - HP_BAR_OFFSET;
        gc.setFill(Color.web("#222"));
        gc.fillRect(barX, barY, HP_BAR_WIDTH, HP_BAR_HEIGHT);
        if (unit.getTeam() == Team.RED) {
            gc.setFill(Color.web("#FF0000"));
        } else {
            gc.setFill(Color.web("#3B82F6"));
        }
        gc.fillRect(barX, barY, HP_BAR_WIDTH * unit.getHp() / MAX_HP, HP_BAR_HEIGHT);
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
