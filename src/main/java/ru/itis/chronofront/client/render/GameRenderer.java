package ru.itis.chronofront.client.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import ru.itis.chronofront.common.Base;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.common.Unit;
import ru.itis.chronofront.common.UnitState;
import ru.itis.chronofront.common.UnitType;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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

    private static final int BASE_HP_BAR_WIDTH = 160;
    private static final int BASE_HP_BAR_HEIGHT = 10;
    private static final int BASE_HP_BAR_Y = 254;

    private final Image base;
    private final Image redBase;

    private final EnumMap<UnitType, UnitSprites> blueHoplite;
    private final EnumMap<UnitType, UnitSprites> redHoplite;

    public GameRenderer() {
        blueHoplite = new EnumMap<>(UnitType.class);
        redHoplite = new EnumMap<>(UnitType.class);
        for(UnitType type : UnitType.values()){
            String path = "/sprites/" + type.getAge().getFolder() + "/" + type.getSprite();
            blueHoplite.put(type, new UnitSprites(loadImage(path + "_blue.png")));
            redHoplite.put(type, new UnitSprites(loadImage(path + "_red.png")));
        }
        base = loadImage("/sprites/bases/antiquity_base_blue.png");
        redBase = loadImage("/sprites/bases/antiquity_base_red.png");
    }

    public void render(GraphicsContext gc, List<Unit> units, Base blue, Base red, double cameraX) {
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
        drawMirrored(gc, red);
        gc.drawImage(base, getBaseFrame(blue) * 96, 0, 96, 96, BLUE_BASE_X, GROUND_Y - 93 * SCALE, 96 * SCALE, 96 * SCALE);
        drawBaseHpBar(gc, blue, BLUE_BASE_X);
        drawBaseHpBar(gc, red, RED_BASE_X);

        for (Unit unit : units) {
            UnitSprites unitSprites = (unit.getTeam() == Team.RED ? redHoplite : blueHoplite).get(unit.getType());
            SpriteAnimation spriteAnimation = unitSprites.get(unit.getState());
            spriteAnimation.draw(gc, unit.getStateTime(), unit.getX(), GROUND_Y, SCALE, unit.getTeam() == Team.RED);
            if (unit.getState() != UnitState.DEAD) {
                drawHpBar(gc, unit);
            }
        }

        gc.restore();
    }

    private void drawBaseHpBar(GraphicsContext gc, Base base, int baseX) {
        double barX = baseX + (BASE_WIDTH - BASE_HP_BAR_WIDTH) / 2.0;
        double hpWidth = (double) BASE_HP_BAR_WIDTH * Math.max(0, base.getHp()) / BASE_HP;
        gc.setFill(Color.web("#222"));
        gc.fillRect(barX - 2, BASE_HP_BAR_Y - 2, BASE_HP_BAR_WIDTH + 4, BASE_HP_BAR_HEIGHT + 4);
        gc.setFill(base.getTeam() == Team.RED ? Color.web("#FF0000") : Color.web("#3B82F6"));
        gc.fillRect(barX, BASE_HP_BAR_Y, hpWidth, BASE_HP_BAR_HEIGHT);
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
        gc.fillRect(barX, barY, HP_BAR_WIDTH * unit.getHp() / unit.getType().getHp(), HP_BAR_HEIGHT);
    }

    private void drawScene(GraphicsContext gc) {
        gc.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, new Stop(0, Color.web("#8fd0f2")), new Stop(1, Color.web("#e4f3f8"))));
        gc.fillRect(0, 0, WIDTH, GROUND_Y);
        gc.setFill(Color.web("#e2c48c"));
        gc.fillRect(0, GROUND_Y, WIDTH, HEIGHT - GROUND_Y);
        gc.setFill(Color.web("#c9a868"));
        gc.fillRect(0, GROUND_Y, WIDTH, 3);
    }

    private int getBaseFrame(Base base) {
        double hp = (double) base.getHp() / BASE_HP;
        if (hp > 0.66) return 0;
        if (hp > 0.33) return 1;
        if (hp > 0) return 2;
        return 3;
    }

    private void drawMirrored(GraphicsContext gc, Base red) {
        gc.save();
        gc.translate(RED_BASE_X + 96 * SCALE, GROUND_Y - 93 * SCALE);
        gc.scale(-1, 1);
        gc.drawImage(redBase, getBaseFrame(red) * 96, 0, 96, 96, 0, 0, 96 * SCALE, 96 * SCALE);
        gc.restore();
    }

    public static Image loadImage(String path) {
        try (InputStream in = GameRenderer.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Не найден ресурс: " + path);
            }
            return new Image(in);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить " + path, e);
        }
    }
}
