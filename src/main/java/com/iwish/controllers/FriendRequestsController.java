/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.iwish.model.Item;
import com.iwish.model.Response;
import com.iwish.model.User;
import com.iwish.network.NetworkManager;
import com.iwish.service.FriendshipService;
import com.iwish.util.Session;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class FriendRequestsController implements Initializable {

    @FXML
    private VBox requestList;
    @FXML
    private Label pageSubtitle;
    @FXML
    private Label topAvatar;

    private String currentUsername;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        setCurrentUsername(Session.getUsername());
        loadRequests();

    }
// Call this from wherever you open the page

    public void setCurrentUsername(String username) {
        currentUsername = username;
        topAvatar.setText(Session.getInitials());
        loadRequests();
         NetworkManager.getInstance().setOnEvent(response -> {
        String event = response.getData().get("event").getAsString();

        Platform.runLater(() -> {
            switch (event) {
                case "FRIENDS_CHANGED":
                       loadRequests();
                    break;
            }
        });
    });
    }

    private void loadRequests() {
        Task<List<User>> task = new Task<>() {
            @Override
            protected List<User> call() throws Exception {
                List<User> requests = FriendshipService.getRequests(currentUsername);
                return requests;
            }
        };

        task.setOnSucceeded(e -> {

            List<User> requests = task.getValue();

            requestList.getChildren().clear();

            for (User request : requests) {
                requestList.getChildren().add(createRequestRow(request));
            }

            updateSubtitle();
        });

        task.setOnFailed(e -> {
            task.getException().printStackTrace();
            pageSubtitle.setText("Error loading requests");
        });

        start(task);
    }

    private HBox createRequestRow(User request) {
        String username = request.getUserName();
        String email = request.getEmail();
        System.out.println("===== GET REQUESTS DEBUG =====");
        System.out.println("Username: " + currentUsername);
        System.out.println("requests from: " + username);
        Label avatar = new Label(initials(username));
        avatar.getStyleClass().addAll(
                "avatar", "avatar-lg", "avatar-square", "avatar-lav");

        Label name = new Label(username);
        name.getStyleClass().add("list-row-title");

        Label emailLabel = new Label(email);
        emailLabel.getStyleClass().add("list-row-sub");

        VBox info = new VBox(2, name, emailLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Region check = new Region();
        check.getStyleClass().addAll("icon", "icon-check");

        Button accept = new Button("Accept", check);
        accept.getStyleClass().addAll("btn", "btn-primary", "btn-sm");

        Button decline = new Button("Decline");
        decline.getStyleClass().addAll("btn", "btn-secondary", "btn-sm");

        HBox row = new HBox(15, avatar, info, spacer, accept, decline);
        row.getStyleClass().add("list-row");
        row.setAlignment(Pos.CENTER_LEFT);

        accept.setOnAction(e -> respond(username, true, row));
        decline.setOnAction(e -> respond(username, false, row));

        return row;
    }

    private void respond(String sender, boolean accepted, HBox row) {
        row.setDisable(true); // blocks double clicks

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if (accepted) {
                    Response response = FriendshipService.acceptRequest(sender,currentUsername);
                    System.out.println("===== GET REQUESTS DEBUG =====");
                    System.out.println("Username: " + currentUsername);
                    System.out.println("Response: " + response);
                    System.out.println("Success: " + response.isSuccess());
                    System.out.println("Message: " + response.getMessage());
                    System.out.println("Data: " + response.getData());
                } else {
                    Response response = FriendshipService.rejectRequest(sender,currentUsername);
                    System.out.println("===== GET REQUESTS DEBUG =====");
                    System.out.println("Username: " + currentUsername);
                    System.out.println("Response: " + response);
                    System.out.println("Success: " + response.isSuccess());
                    System.out.println("Message: " + response.getMessage());
                    System.out.println("Data: " + response.getData());
                }
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            requestList.getChildren().remove(row);
            updateSubtitle();
        });

        task.setOnFailed(e -> {
            task.getException().printStackTrace();
            row.setDisable(false);
        });

        start(task);
    }

    private void updateSubtitle() {
        int count = requestList.getChildren().size();
        pageSubtitle.setText(count == 0
                ? "No pending requests."
                : count + " pending request(s)");
    }

    private String initials(String name) {
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private void start(Task<?> task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

}
