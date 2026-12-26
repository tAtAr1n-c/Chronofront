package ru.itis.chronofront.client;

import javafx.scene.layout.VBox;

import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import java.util.function.Consumer;

public class ChatPane extends VBox {

    private final TextArea messages = new TextArea();
    private final TextField input= new TextField();

    public ChatPane(Consumer<String> onSend){
        super(4);
        setMaxSize(230, 140);
        getStylesheets().add(ChatPane.class.getResource("/styles/chat.css").toExternalForm());
        getStyleClass().add("chat");
        messages.setEditable(false);
        messages.setWrapText(true);
        messages.setFocusTraversable(false);
        input.setPromptText("Сообщение");
        input.setFocusTraversable(false);
        input.setOnAction(event -> {
            String text = input.getText().trim();
            if(text.isEmpty()) return;
            onSend.accept(text);
            addMessage("Я: " + text);
            input.clear();
            getParent().requestFocus();
        });
        getChildren().addAll(messages, input);
    }


    public void addMessage(String text){
        messages.appendText(text+"\n");
    }
}
