package ru.itis.chronofront.client;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MenuPane extends VBox {

    private final TextField hostField = new TextField("localhost");
    private final TextField codeField = new TextField();
    private final Label message = new Label();

    public MenuPane(Runnable onCreateRoom, Runnable onJoinRoom) {
        super(10);
        getStylesheets().add(MenuPane.class.getResource("/styles/menu.css").toExternalForm());
        getStyleClass().add("menu");
        setAlignment(Pos.CENTER);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        Label title = new Label("Chronofront");
        title.getStyleClass().add("title");
        message.getStyleClass().add("message");

        Button createButton = new Button("Создать комнату");
        createButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setOnAction(event -> onCreateRoom.run());

        codeField.setPromptText("Код комнаты");
        Button joinButton = new Button("Войти");
        joinButton.setOnAction(event -> onJoinRoom.run());
        HBox joinRow = new HBox(8, codeField, joinButton);

        getChildren().addAll(title, message, new Label("Адрес сервера"), hostField, createButton, joinRow);
    }

    public String getHost() {
        return hostField.getText().trim();
    }

    public String getCode() {
        return codeField.getText().trim();
    }

    public void showMessage(String text) {
        message.setText(text);
    }
}
