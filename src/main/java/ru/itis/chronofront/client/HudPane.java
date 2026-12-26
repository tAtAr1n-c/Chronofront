package ru.itis.chronofront.client;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import ru.itis.chronofront.client.render.GameRenderer;
import ru.itis.chronofront.common.Age;
import ru.itis.chronofront.common.Player;
import ru.itis.chronofront.common.Team;
import ru.itis.chronofront.common.UnitType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static ru.itis.chronofront.common.GameConfig.MAX_QUEUE;

public class HudPane extends BorderPane {

    private static final int FRAME_SIZE = 48;
    private static final int QUEUE_ICON_SIZE = 24;

    private final Label goldLabel = new Label();
    private final Label xpLabel = new Label();
    private final HBox unitCards = new HBox(8);
    private final List<ImageView> queueIcons = new ArrayList<>();
    private final ProgressBar buildProgress = new ProgressBar(0);
    private final Map<UnitType, Image> unitImages = new EnumMap<>(UnitType.class);
    private final Team team;
    private final Consumer<UnitType> onBuyUnit;

    public HudPane(Team team, Consumer<UnitType> onBuyUnit) {
        this.team = team;
        this.onBuyUnit = onBuyUnit;
        getStylesheets().add(HudPane.class.getResource("/styles/hud.css").toExternalForm());

        goldLabel.setGraphic(new Circle(7, Color.web("#ffd257")));
        goldLabel.getStyleClass().add("gold-label");
        xpLabel.getStyleClass().add("xp-label");
        HBox resources = new HBox(8, goldLabel, xpLabel);
        resources.getStyleClass().add("resources");
        setTop(resources);

        unitCards.setAlignment(Pos.CENTER);
        unitCards.getStyleClass().add("unit-cards");
        VBox queue = createQueue();
        StackPane bottom = new StackPane(queue, unitCards);
        StackPane.setAlignment(queue, Pos.CENTER_LEFT);
        setBottom(bottom);

        showAge(Age.ANTIQUITY);
    }

    public void update(Player player) {
        goldLabel.setText(String.valueOf((int) player.getGold()));
        xpLabel.setText("Опыт " + player.getXp());
        for (Node card : unitCards.getChildren()) {
            UnitType type = (UnitType) card.getUserData();
            card.setDisable(player.getGold() < type.getCost() || player.getQueue().size() >= MAX_QUEUE);
        }
        updateQueue(player);
    }

    private void updateQueue(Player player) {
        List<UnitType> types = new ArrayList<>(player.getQueue());
        for (int i = 0; i < queueIcons.size(); i++) {
            queueIcons.get(i).setImage(i < types.size() ? getUnitImage(types.get(i)) : null);
        }
        if (types.isEmpty()) {
            buildProgress.setProgress(0);
        } else {
            buildProgress.setProgress(1 - player.getBuildTimer() / types.get(0).getRole().getBuildTime());
        }
    }

    private VBox createQueue() {
        HBox slots = new HBox(3);
        for (int i = 0; i < MAX_QUEUE; i++) {
            ImageView icon = createIcon(null);
            icon.setFitWidth(QUEUE_ICON_SIZE);
            icon.setFitHeight(QUEUE_ICON_SIZE);
            queueIcons.add(icon);
            StackPane slot = new StackPane(icon);
            slot.getStyleClass().add("queue-slot");
            slots.getChildren().add(slot);
        }
        buildProgress.getStyleClass().add("build-progress");
        buildProgress.setMaxWidth(Double.MAX_VALUE);
        VBox queue = new VBox(4, slots, buildProgress);
        queue.getStyleClass().add("queue");
        queue.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return queue;
    }

    private Image getUnitImage(UnitType type) {
        String color = team == Team.BLUE ? "_blue.png" : "_red.png";
        return unitImages.computeIfAbsent(type, t ->
                GameRenderer.loadImage("/sprites/" + t.getAge().getFolder() + "/" + t.getSprite() + color));
    }

    private ImageView createIcon(Image image) {
        ImageView icon = new ImageView(image);
        icon.setViewport(new Rectangle2D(0, 0, FRAME_SIZE, FRAME_SIZE));
        icon.setSmooth(false);
        return icon;
    }

    public void showAge(Age age) {
        unitCards.getChildren().clear();
        for (UnitType type : UnitType.values()) {
            if (type.getAge() == age) {
                unitCards.getChildren().add(createCard(type));
            }
        }
    }

    private Button createCard(UnitType type) {
        Button card = new Button(String.valueOf(type.getCost()), createIcon(getUnitImage(type)));
        card.setContentDisplay(ContentDisplay.TOP);
        card.setFocusTraversable(false);
        card.setUserData(type);
        card.getStyleClass().add("unit-card");
        card.setOnAction(event -> onBuyUnit.accept(type));
        return card;
    }
}
