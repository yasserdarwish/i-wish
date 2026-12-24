package com.iwish;

import com.iwish.network.NetworkManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import com.iwish.service.ChatService;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    
    private static NetworkManager networkManager;

    public static NetworkManager getNetworkManager() {
        return networkManager;
    }

    @Override
    public void start(Stage stage) throws IOException {
        
       // networkManager = new NetworkManager();
        //use the singleton
        networkManager = NetworkManager.getInstance();
        networkManager.setOnEvent(ChatService::handleEvent);
        try{
            networkManager.connect("localhost", 5005);
            System.out.println("Connected successfully");
        } catch (IOException e){
            System.out.println("Could not connect to server");
        }
        
        scene = new Scene(loadFXML("fxml/Register"), 1280, 800);
        stage.setScene(scene);
        stage.show();
    }
    
    @Override
    public void stop(){
        if (networkManager != null){
            try {
                networkManager.disconnect();
            } catch (IOException ex) {
                System.getLogger(App.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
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