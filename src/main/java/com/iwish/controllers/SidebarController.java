
package com.iwish.controllers;

import com.iwish.App;
import com.iwish.util.Session;
import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import com.iwish.service.ChatService;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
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

        Session.clear();
        navigateTo("/com/iwish/fxml/SignIn.fxml");
    }

}
