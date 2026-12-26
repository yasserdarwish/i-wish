
package com.iwish.controllers;

import com.iwish.App;
import com.iwish.model.Response;
import com.iwish.model.User;
import com.iwish.service.AuthService;
import com.iwish.util.Session;
import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import com.iwish.service.ChatService;
import com.iwish.util.JsonUtil;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;

public class SidebarController implements Initializable {

    @FXML
    private HBox userRow;

    @FXML
    private HBox signOutItem;

    @FXML
    private Label sidebarUserName;

    @FXML
    private Label sidebarAvatar;
    @FXML
    private VBox sidebarRoot;
    @FXML
    private Label sidebarUserRole;
    @FXML
    private Label signOutLabel;
    
    private final AuthService authService = new AuthService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        sidebarUserName.setText(Session.getUsername());
        sidebarAvatar.setText(Session.getInitials());
    }    

    @FXML
    private void openWishlist() throws IOException {
        navigateTo("/com/iwish/fxml/MyWishlist.fxml");
    }

    @FXML
    private void openFriends() throws IOException {
        navigateTo("/com/iwish/fxml/Friends.fxml");
    }

    @FXML
    private void openRequests() throws IOException {
        navigateTo("/com/iwish/fxml/FriendRequests.fxml");
    }

    @FXML
    private void openChats() throws IOException {
        navigateTo("/com/iwish/fxml/DirectChat.fxml");
    }

    @FXML
    private void openNotifications() throws IOException {
        navigateTo("/com/iwish/fxml/Notifications.fxml");
    }

    @FXML
    private void openProfile() throws IOException {
        navigateTo("/com/iwish/fxml/Profile.fxml");
    }

    private void navigateTo(String fxmlPath) throws IOException {

        // Check resource
        URL resource = getClass().getResource(fxmlPath);

        if (resource == null) {
            System.err.println("FXML NOT FOUND: " + fxmlPath);
            return;
        }

        // Load the complete screen (including its sidebar)
        FXMLLoader loader = new FXMLLoader(resource);
        //Prevents incoming messages from updating the old chat screen after navigation.
        ChatService.setOnMessage(null);
        Parent screen = loader.load();

        // Get the current scene
        Scene currentScene = userRow.getScene();

        if (currentScene == null) {
            System.err.println("ERROR: Current scene is null!");
            return;
        }

        // Replace the entire screen
        currentScene.setRoot(screen);

        System.out.println("Successfully navigated to: " + fxmlPath);
    }
    
    @FXML
    private void signOut() throws IOException {
        Task<Response> task = new Task<>() {
            @Override
            protected Response call() throws Exception {
                return authService.signout();
            }
        };
        
        task.setOnSucceeded(e -> {

            Response response = task.getValue();

            if (response.isSuccess()) {
                Session.clear();
                try {
                    navigateTo("/com/iwish/fxml/SignIn.fxml");
                } catch (IOException ex) {
                    System.getLogger(SidebarController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Sign out");
                alert.setHeaderText(null);
                alert.setContentText(response.getMessage());
                alert.showAndWait();
            }

        });

        task.setOnFailed(e -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Warning");
            alert.setHeaderText(null);
            alert.setContentText("Connection Error. Please connect to server");
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

}
