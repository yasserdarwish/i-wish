package com.iwish;

import com.iwish.controllers.AlertDialogController;
import com.iwish.network.NetworkManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import com.iwish.service.ChatService;
import javafx.application.Platform;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        NetworkManager network = NetworkManager.getInstance();
        network.setOnChatEvent(ChatService::handleEvent);

        scene = new Scene(loadFXML("fxml/SignIn"), 1280, 800);
        stage.setScene(scene);
        stage.show();   // must come before the alert

        network.setOnDisconnect(() -> Platform.runLater(() -> showErrorAndExit(stage)));

        try {
            network.connect("localhost", 5005);
            System.out.println("Connected successfully");
        } catch (IOException e) {
            showErrorAndExit(stage);
        }
    }

    @Override
    public void stop() {

        if (NetworkManager.getInstance() != null) {
            try {
                NetworkManager.getInstance().setOnDisconnect(null);
                NetworkManager.getInstance().disconnect();
            } catch (IOException ex) {
                System.getLogger(App.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }

    private void showErrorAndExit(Stage stage) {
        AlertDialogController.showError(stage, "Connection Lost",
                "We couldn't reach the i-Wish server. Please make sure it's running, then open the app again.");
        Platform.exit();
    }

    public static void setRoot(String fxml) throws IOException {

        ChatService.setOnMessage(null);

        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}
