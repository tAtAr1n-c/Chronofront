package ru.itis.chronofront;

import javafx.application.Application;
import ru.itis.chronofront.client.ClientApp;
public class Launcher {
    public static void main(String[] args) {
        Application.launch(ClientApp.class, args);
    }
}
