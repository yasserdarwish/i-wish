package com.iwish;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

public class SecretGiftChatTestApp extends Application {
//private String username = System.getProperty("test.username", "omar");

    @Override
    public void start(Stage stage) throws Exception {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Chat Test");
        dialog.setHeaderText("Enter your test username");

        String username = dialog.showAndWait().orElse(null);

        if (username == null || username.isBlank()) {
            Platform.exit();
            return;
        }

        System.setProperty("test.username", username.trim());

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/com/iwish/fxml/SecretGiftChat.fxml"));

        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Secret Gift Chat - " + username);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
