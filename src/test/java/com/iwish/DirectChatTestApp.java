package com.iwish;

import com.iwish.network.NetworkManager;
import com.iwish.service.ChatService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import com.iwish.service.ChatService;
public class DirectChatTestApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Private Chat Test");
        dialog.setHeaderText("Enter your test username");

        String username = dialog.showAndWait().orElse(null);

        if (username == null || username.isBlank()) {
            Platform.exit();
            return;
        }

        System.setProperty("test.username", username.trim());

        NetworkManager manager = NetworkManager.getInstance();
        manager.setOnEvent(ChatService::handleEvent);
        manager.connect("localhost", 5005);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/iwish/fxml/DirectChat.fxml")
        );

        stage.setTitle("Direct Chat - " + username);
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        ChatService.setOnMessage(null);
        NetworkManager.getInstance().disconnect();
    }

    public static void main(String[] args) {
        launch(args);
    }
}