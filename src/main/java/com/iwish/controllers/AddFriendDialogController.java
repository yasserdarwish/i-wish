package com.iwish.controllers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import com.iwish.model.Request;
import com.iwish.model.Response;
import com.iwish.network.RequestType;
import com.iwish.network.NetworkManager;
import com.iwish.service.FriendshipService;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Window;

public class AddFriendDialogController implements Initializable {

    @FXML
    private VBox dialogCard;

    @FXML
    private Button closeButton;

    @FXML
    private TextField searchField;

    @FXML
    private Label userCountLabel;

    @FXML
    private VBox usersContainer;

    @FXML
    private Label emptyLabel;

    @FXML
    private Button cancelButton;

    private String currentUsername;

    private final List<JsonObject> allUsers = new ArrayList<>();
    private final Set<String> sentRequests = new HashSet<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> filterUsers()
        );
    }

    // Called after loading the dialog
    public void setUserName(String currentUsername) {

        this.currentUsername = currentUsername;

        loadUsers(currentUsername);
    }

    // Load all users and existing friends
    private void loadUsers(String currentUsername) {

        usersContainer.getChildren().clear();

        emptyLabel.setVisible(false);
        emptyLabel.setManaged(false);

        userCountLabel.setText("Loading...");

        Task<JsonArray> task = new Task<>() {

            @Override
            protected JsonArray call() throws Exception {

                // Get all users
                JsonObject data = new JsonObject();

                // An empty search term should return all users.
                data.addProperty("username", currentUsername);
                data.addProperty("searchterm", "");

                Request request = new Request(
                        RequestType.SEARCH_USER,
                        data
                );

                Response userResponse
                        = NetworkManager.getInstance().sendRequest(request);

                if (userResponse == null || !userResponse.isSuccess()) {
                    throw new Exception(
                            userResponse == null
                                    ? "No response from server."
                                    : userResponse.getMessage()
                    );
                }

                return userResponse.getData().getAsJsonArray("notFriends");
            }
        };

        task.setOnSucceeded(event -> {

            allUsers.clear();

            JsonArray result = task.getValue();

            if (result != null) {
                for (JsonElement element : result) {
                    if (element.isJsonObject()) {
                        allUsers.add(element.getAsJsonObject());
                    }
                }
            }

            filterUsers();
        });

        task.setOnFailed(event -> {

            task.getException().printStackTrace();

            userCountLabel.setText("Failed to load users.");
            showEmptyMessage("Could not load users. Please try again.");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // Search locally by username or email
    private void filterUsers() {

        String search = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);

        usersContainer.getChildren().clear();

        int count = 0;

        for (JsonObject user : allUsers) {

            String username = getString(user, "userName");
            String email = getString(user, "email");

            if (username == null) {
                continue;
            }

            // Search username or email
            boolean matches
                    = username.toLowerCase(Locale.ROOT).contains(search)
                    || (email != null
                    && email.toLowerCase(Locale.ROOT).contains(search));

            if (!matches) {
                continue;
            }

            usersContainer.getChildren().add(createUserCard(user));
            count++;
        }

        userCountLabel.setText(
                count + (count == 1 ? " user" : " users")
        );

        if (count == 0) {
            showEmptyMessage(
                    search.isEmpty()
                    ? "No new people to add."
                    : "No matching users found."
            );
        } else {
            emptyLabel.setVisible(false);
            emptyLabel.setManaged(false);
        }
    }

    // Create one user card
    private HBox createUserCard(JsonObject user) {

        String username = getString(user, "userName");
        String email = getString(user, "email");

        // Name
        Label nameLabel = new Label(username);
        nameLabel.getStyleClass().add("list-row-title");

        // Email
        Label emailLabel = new Label(email == null ? "" : email);
        emailLabel.getStyleClass().add("list-row-sub");

        VBox info = new VBox(2);
        info.getChildren().addAll(nameLabel, emailLabel);

        // Avatar (safe even if the username is 1 character)
        Label avatar = new Label(
                username.substring(0, Math.min(2, username.length()))
                        .toUpperCase(Locale.ROOT)
        );
        avatar.getStyleClass().addAll(
                "avatar", "avatar-lg", "avatar-square", "avatar-lav"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Action button
        Button actionButton = new Button();
        actionButton.getStyleClass().addAll("btn", "btn-sm");

        if (sentRequests.contains(username.toLowerCase(Locale.ROOT))) {
            actionButton.setText("Request Sent");
            actionButton.setDisable(true);
            actionButton.getStyleClass().add("btn-secondary");
        } else {
            actionButton.setText("Send Request");
            actionButton.getStyleClass().add("btn-primary");
            actionButton.setOnAction(e
                    -> sendFriendRequest(username, actionButton));
        }

        // Row
        HBox row = new HBox(15);
        row.getStyleClass().add("list-row");
        row.setAlignment(Pos.CENTER_LEFT);
        row.getChildren().addAll(avatar, info, spacer, actionButton);

        return row;
    }

    // Send friend request
    private void sendFriendRequest(
            String friendUsername,
            Button actionButton) {

        actionButton.setDisable(true);
        actionButton.setText("Sending...");

        Task<Response> task = new Task<>() {

            @Override
            protected Response call() throws Exception {

                return FriendshipService.sendRequest(
                        currentUsername,
                        friendUsername
                );
            }
        };

        task.setOnSucceeded(event -> {
            sentRequests.add(
                    friendUsername.toLowerCase(Locale.ROOT)
            );
            System.out.println("Send request result: " + task.getValue());
            actionButton.setText("Request Sent");
            actionButton.setDisable(true);
            actionButton.getStyleClass().remove("btn-primary");
            actionButton.getStyleClass().add("btn-secondary");

        });

        task.setOnFailed(event -> {

            String message = task.getException().getMessage();

            if (message != null && message.contains("already exists")) {
                sentRequests.add(friendUsername.toLowerCase(Locale.ROOT));
                actionButton.setText("Request Sent");
                actionButton.setDisable(true);
                actionButton.getStyleClass().remove("btn-primary");
                actionButton.getStyleClass().add("btn-secondary");
            } else {
                task.getException().printStackTrace();
                actionButton.setText("Send Request");
                actionButton.setDisable(false);
            }
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // Display empty state
    private void showEmptyMessage(String message) {

        emptyLabel.setText(message);
        emptyLabel.setVisible(true);
        emptyLabel.setManaged(true);
    }

    // Safely read JSON strings
    private static String getString(JsonObject object, String key) {

        if (object == null || !object.has(key)
                || object.get(key).isJsonNull()) {
            return null;
        }

        return object.get(key).getAsString();
    }

    @FXML
    private void onClose(javafx.event.ActionEvent event) {

        Window window = dialogCard.getScene().getWindow();
        window.hide();
    }
}
