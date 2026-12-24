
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

    private final Set<String> friends = new HashSet<>();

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

        loadUsers();
    }

    // Load all users and existing friends
    private void loadUsers() {

        usersContainer.getChildren().clear();

        emptyLabel.setVisible(false);
        emptyLabel.setManaged(false);

        userCountLabel.setText("Loading...");

        Task<Void> task = new Task<>() {

            @Override
            protected Void call() throws Exception {

                // Get all users
                JsonObject data = new JsonObject();

                // An empty search term should return all users.
                // Make sure this matches the key used in RequestRouter.
                data.addProperty("users", "");

                Request request = new Request(
                        RequestType.SEARCH_USER,
                        data
                );

                Response userResponse =
                        NetworkManager.getInstance().sendRequest(request);

                if (userResponse == null || !userResponse.isSuccess()) {
                    throw new Exception(
                            userResponse == null
                                    ? "No response from server."
                                    : userResponse.getMessage()
                    );
                }

                JsonArray userArray =
                        userResponse.getData().getAsJsonArray("users");

                if (userArray != null) {
                    for (JsonElement element : userArray) {
                        if (element.isJsonObject()) {
                            allUsers.add(element.getAsJsonObject());
                        }
                    }
                }

                // Get existing friends
                Response friendResponse =
                        FriendshipService.getFriends(currentUsername);

                if (friendResponse != null && friendResponse.isSuccess()) {

                    JsonArray friendArray =
                            friendResponse.getData().getAsJsonArray("friends");

                    if (friendArray != null) {
                        for (JsonElement element : friendArray) {

                            JsonObject friend = element.getAsJsonObject();

                            String username = getString(
                                    friend, "userName"
                            );

                            if (username != null) {
                                friends.add(username.toLowerCase(Locale.ROOT));
                            }
                        }
                    }
                }

                return null;
            }
        };

        task.setOnSucceeded(event -> filterUsers());

        task.setOnFailed(event -> {

            task.getException().printStackTrace();

            userCountLabel.setText("Unable to load users");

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

        String key = username.toLowerCase(Locale.ROOT);

        // Exclude current user
        if (username.equalsIgnoreCase(currentUsername)) {
            continue;
        }

        // Exclude existing friends
        if (friends.contains(key)) {
            continue;
        }

        // Search by username or email
        boolean matches =
                username.toLowerCase(Locale.ROOT).contains(search)
                || (email != null &&
                email.toLowerCase(Locale.ROOT).contains(search));

        if (!matches) {
            continue;
        }

        usersContainer.getChildren().add(createUserCard(user));

        count++;
    }

    userCountLabel.setText(count + (count == 1 ? " user" : " users"));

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

        HBox card = new HBox(12);
        card.getStyleClass().add("user-card");
        card.setAlignment(Pos.CENTER_LEFT);

        // Avatar
        Label avatar = new Label(
                username.substring(0, 1).toUpperCase(Locale.ROOT)
        );

        avatar.getStyleClass().add("user-avatar");

        // User information
        VBox information = new VBox(4);
        information.getStyleClass().add("user-info");

        Label nameLabel = new Label(username);
        nameLabel.getStyleClass().add("user-name");

        Label emailLabel = new Label(
                email == null ? "" : email
        );

        emailLabel.getStyleClass().add("user-email");

        information.getChildren().addAll(nameLabel, emailLabel);

        HBox.setHgrow(information, Priority.ALWAYS);

        // Action button
        Button actionButton = new Button();

        String key = username.toLowerCase(Locale.ROOT);

        if (sentRequests.contains(key)) {

            actionButton.setText("Friends");
            actionButton.setDisable(true);
            actionButton.getStyleClass().add("btn-secondary");

        } else if (sentRequests.contains(key)) {

            actionButton.setText("Request Sent");
            actionButton.setDisable(true);
            actionButton.getStyleClass().add("btn-secondary");

        } else {

            actionButton.setText("Send Request");
            actionButton.getStyleClass().add("btn-primary");

            actionButton.setOnAction(e ->
                    sendFriendRequest(username, actionButton)
            );
        }

        card.getChildren().addAll(
                avatar,
                information,
                actionButton
        );

        return card;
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

            if (Boolean.TRUE.equals(task.getValue())) {

                sentRequests.add(
                        friendUsername.toLowerCase(Locale.ROOT)
                );

                actionButton.setText("Request Sent");
                actionButton.getStyleClass().remove("btn-primary");
                actionButton.getStyleClass().add("btn-secondary");

            } else {

                actionButton.setText("Send Request");
                actionButton.setDisable(false);
            }
        });

        task.setOnFailed(event -> {

            task.getException().printStackTrace();

            actionButton.setText("Send Request");
            actionButton.setDisable(false);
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
