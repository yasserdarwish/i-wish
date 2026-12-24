package com.iwish.controllers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.iwish.model.Response;
import com.iwish.network.NetworkManager;
import com.iwish.service.FriendshipService;
import java.io.IOException;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.Node;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

public class FriendsController implements Initializable {

    @FXML
    private Label topbarTitle;
    @FXML
    private StackPane bellButton;
    @FXML
    private Label topAvatar;
    @FXML
    private ScrollPane contentScroll;
    @FXML
    private Label pageTitle;
    @FXML
    private Label pageSubtitle;
    @FXML
    private Button addFriendButton;
    @FXML
    private HBox searchBox;
    @FXML
    private TextField friendSearchField;
    @FXML
    private Label friendCount;
    @FXML
    private VBox friendList;

    private String currentUsername;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        friendSearchField.textProperty().addListener(
                (obs, oldValue, newValue) -> searchFriends(newValue)
        );
        setCurrentUsername("malak_test");
    }

    @FXML
    private void onAddFriend(ActionEvent event) {
        addFriend();
    }

    // Receive logged-in username
    public void setCurrentUsername(String username) {
        currentUsername = username;
        loadFriends();
    }

    // Get friends from server
    private void loadFriends() {

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() throws Exception {
                NetworkManager.getInstance()
                        .connect("127.0.0.1", 5005);
                return FriendshipService.getFriends(currentUsername);
            }
        };

        task.setOnSucceeded(e -> {

            Response response = task.getValue();

            System.out.println("===== GET FRIENDS DEBUG =====");
            System.out.println("Username: " + currentUsername);
            System.out.println("Response: " + response);
            System.out.println("Success: " + response.isSuccess());
            System.out.println("Message: " + response.getMessage());
            System.out.println("Data: " + response.getData());

            if (response == null || !response.isSuccess()) {
                friendCount.setText("Failed to load friends");
                return;
            }

            JsonArray friends = response.getData()
                    .getAsJsonObject()
                    .getAsJsonArray("friends");

            System.out.println("Friends count: " + friends.size());
            friendList.getChildren().clear();

            for (int i = 0; i < friends.size(); i++) {

                JsonObject friend = friends.get(i).getAsJsonObject();

                String username = friend.get("userName").getAsString();
                String email = friend.get("email").getAsString();

                // Friend name
                Label name = new Label(username);
                name.getStyleClass().add("list-row-title");

                // Friend email
                Label emailLabel = new Label(email);
                emailLabel.getStyleClass().add("list-row-sub");

                VBox info = new VBox(2);
                info.getChildren().addAll(name, emailLabel);

                // Friend row
                HBox row = new HBox(15);
                row.getStyleClass().add("list-row");

                Label avatar = new Label(
                        username.substring(0, 2).toUpperCase()
                );

                avatar.getStyleClass().addAll(
                        "avatar", "avatar-lg", "avatar-square", "avatar-lav"
                );

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Button viewButton = new Button("View Wish List");
                Button chatButton = new Button("Chat");
                Button removeButton = new Button("Remove");

                viewButton.getStyleClass().addAll(
                        "btn", "btn-secondary", "btn-sm"
                );

                chatButton.getStyleClass().addAll("btn", "btn-ghost");
                removeButton.getStyleClass().addAll("btn", "btn-ghost");

                row.getChildren().addAll(
                        avatar, info, spacer,
                        viewButton, chatButton, removeButton
                );
                viewButton.setOnAction(event -> {
                    System.out.println("Open wishlist of: " + username);
                });

                chatButton.setOnAction(event -> {
                    System.out.println("Open chat with: " + username);
                });
                removeButton.setOnAction(event -> {
                    deleteFriend(username);
                });

                friendList.getChildren().add(row);
            }

            friendCount.setText(friends.size() + " friends");
        });

        task.setOnFailed(e -> {
            task.getException().printStackTrace();
            friendCount.setText("Error loading friends");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void deleteFriend(String friendUsername) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/iwish/fxml/DeleteUserDialog.fxml"
                    )
            );

            Parent root = loader.load();

            DeleteUserDialogController dialog = loader.getController();

            dialog.setFriend(currentUsername, friendUsername, () -> {
                loadFriends();
            });

            Stage stage = new Stage(StageStyle.TRANSPARENT);

            stage.initModality(Modality.APPLICATION_MODAL);

            Window owner = friendList.getScene().getWindow();

            stage.initOwner(owner);

            stage.setOnShown(e -> {
                stage.setX(
                        owner.getX() + (owner.getWidth() - stage.getWidth()) / 2
                );

                stage.setY(
                        owner.getY() + (owner.getHeight() - stage.getHeight()) / 2
                );
            });

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);

            stage.setScene(scene);

            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

   private void addFriend() {

    try {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/com/iwish/fxml/AddFriendDialog.fxml"
                )
        );

        Parent root = loader.load();

        AddFriendDialogController dialog = loader.getController();

        dialog.setUserName(currentUsername);

        Stage stage = new Stage(StageStyle.TRANSPARENT);

        stage.initModality(Modality.APPLICATION_MODAL);

        Window owner = friendList.getScene().getWindow();
        
        stage.initOwner(owner);

        // Blur background
        Node background = owner.getScene().getRoot();

        GaussianBlur blur = new GaussianBlur(8);
        background.setEffect(blur);

        stage.setOnShown(e -> {

            stage.setX(
                    owner.getX() + (owner.getWidth() - stage.getWidth()) / 2
            );

            stage.setY(
                    owner.getY() + (owner.getHeight() - stage.getHeight()) / 2
            );
        });

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);

        stage.setScene(scene);

        // Remove blur when dialog closes
        stage.setOnHidden(e -> {
            background.setEffect(null);
        });

        stage.showAndWait();

    } catch (IOException e) {
        e.printStackTrace();
    }
}
    // Search friends
    private void searchFriends(String keyword) {

        String search = keyword.toLowerCase();

        for (javafx.scene.Node node : friendList.getChildren()) {

            HBox row = (HBox) node;

            VBox info = (VBox) row.getChildren().get(1);

            Label name = (Label) info.getChildren().get(0);
            Label email = (Label) info.getChildren().get(1);

            boolean match
                    = name.getText().toLowerCase().contains(search)
                    || email.getText().toLowerCase().contains(search);

            row.setVisible(match);
            row.setManaged(match);
        }
    }
}
