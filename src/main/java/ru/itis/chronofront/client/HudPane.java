package ru.itis.chronofront.client;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import ru.itis.chronofront.client.render.GameRenderer;
import ru.itis.chronofront.common.Age;
import ru.itis.chronofront.common.UnitType;

import java.util.function.Consumer;

public class HudPane extends BorderPane {

    private static final int FRAME_SIZE = 48;

    private final HBox unitCards = new HBox(8);
    private final Consumer<UnitType> onBuyUnit;

    public HudPane(Consumer<UnitType> onBuyUnit) {
        this.onBuyUnit = onBuyUnit;
        getStylesheets().add(HudPane.class.getResource("/styles/hud.css").toExternalForm());

        unitCards.setAlignment(Pos.CENTER);
        unitCards.getStyleClass().add("unit-cards");
        setBottom(unitCards);

        showAge(Age.ANTIQUITY);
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
        String path = "/sprites/" + type.getAge().getFolder() + "/" + type.getSprite() + "_blue.png";
        ImageView icon = new ImageView(GameRenderer.loadImage(path));
        icon.setViewport(new Rectangle2D(0, 0, FRAME_SIZE, FRAME_SIZE));
        icon.setSmooth(false);

        Button card = new Button(String.valueOf(type.getCost()), icon);
        card.setContentDisplay(ContentDisplay.TOP);
        card.setFocusTraversable(false);
        card.getStyleClass().add("unit-card");
        card.setOnAction(event -> onBuyUnit.accept(type));
        return card;
    }
}
