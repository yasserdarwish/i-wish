/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.App;
import com.iwish.helper.Dialog;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.ScrollPane;

import com.iwish.model.Item;
import com.iwish.model.Wish;
import com.iwish.service.WishService;
import java.io.IOException;

import java.util.List;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import javafx.concurrent.Task;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author malak
 */
public class FriendsWishListController implements Initializable {

    @FXML
    private Label topbarTitle;
    @FXML
    private StackPane bellButton;
    @FXML
    private Label topAvatar;
    @FXML
    private ScrollPane contentScroll;
    @FXML
    private Button backButton;
    @FXML
    private HBox friendBanner;
    @FXML
    private Label friendAvatar;
    @FXML
    private Label friendName;
    @FXML
    private Label statusLabel;
    @FXML
    private FlowPane wishListFlow;

    private String friendUsername;

    private static final double CARD_WIDTH = 240;
    private static final double PHOTO_HEIGHT = 170;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }

    @FXML
    private void onBackToFriends(ActionEvent event) {
        System.out.println("Back button clicked!");

        try {
            App.setRoot("fxml/Friends");
            System.out.println("Friends screen loaded!");

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void setFriendUsername(String username) {

        this.friendUsername = username;

        friendName.setText(username + "'s Wish List");
        // Set avatar to first two letters
        if (username != null && !username.isBlank()) {
            String avatar = username.substring(
                    0,
                    Math.min(2, username.length())
            ).toUpperCase();

            friendAvatar.setText(avatar);
        }
        loadWishlist();
    }

    private void loadWishlist() {

        statusLabel.setText("Loading wishlist...");
        wishListFlow.getChildren().clear();

        Task<List<Wish>> task = new Task<>() {

            @Override
            protected List<Wish> call() throws Exception {

                return WishService.getMyWishes(friendUsername);
            }
        };

        task.setOnSucceeded(event -> {

            List<Wish> wishes = task.getValue();
            
            wishListFlow.getChildren().clear();

            if (wishes.isEmpty()) {
                statusLabel.setText(
                        "This friend hasn't added any wishes yet."
                );
                return;
            }

            statusLabel.setText("");

            for (Wish wish : wishes) {
                wishListFlow.getChildren().add(buildWishCard(wish));
            }
        });

        task.setOnFailed(event -> {

            task.getException().printStackTrace();

            statusLabel.setText(
                    "Could not load wishlist. Check server connection."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private VBox buildWishCard(Wish wish) {

        Item item = wish.getItem();

        VBox card = new VBox();

        // Item image
        StackPane photo = buildWishImage(item.getImage());
       

        // Item name
        Label name = new Label(item.getName());
        name.getStyleClass().add("wish-title");
        name.setWrapText(true);

        // Item price
        Label price = new Label(String.format("$%.0f", item.getPrice()));
        price.getStyleClass().add("wish-price-strong");

        // Collected amount
        double total = item.getPrice();
        double collected = wish.getCollectedAmount();

        double progress = total > 0
                ? Math.min(collected / total, 1.0)
                : 0;

        Label collectedLabel = new Label(
                String.format("$%.0f of $%.0f", collected, total)
        );
        collectedLabel.getStyleClass().add("wish-price-strong");

        card.getStyleClass().add("wish-card");
        card.setStyle("-fx-min-width: 240; -fx-pref-width: 240; -fx-max-width: 240;");

// after creating name
        name.setMinHeight(52);
        name.setPrefHeight(52);
        name.setMaxHeight(52);

// replaces the "wish-price-strong" line for collectedLabel
        collectedLabel.getStyleClass().add("wish-price");
        Label percentLabel = new Label(
                String.format("%.0f%%", progress * 100)
        );
        percentLabel.getStyleClass().add("wish-percent");

        HBox progressInfo = new HBox(
                4,
                collectedLabel,
                new Region(),
                percentLabel
        );

        HBox.setHgrow(
                progressInfo.getChildren().get(1),
                Priority.ALWAYS
        );

        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.getStyleClass().add("progress-bar");

        // Remaining amount
        double remaining = Math.max(total - collected, 0);

        Label note = new Label(
                remaining == 0
                        ? "Fully funded!"
                        : String.format("$%.0f remaining", remaining)
        );

        note.getStyleClass().add(
                remaining == 0 ? "wish-note-done" : "wish-note"
        );

        // Details
        VBox details = new VBox(
                8,
                name,
                price,
                progressInfo,
                progressBar,
                note
        );
        details.getStyleClass().add("wish-body");

        // Buttons
        Button contributeButton = new Button("Contribute");
        contributeButton.getStyleClass().addAll(
                "btn", "btn-primary"
        );
        contributeButton.setMaxWidth(Double.MAX_VALUE);
        contributeButton.setOnAction(e -> {
            Stage window = (Stage) contributeButton.getScene().getWindow();
            new Dialog().showContribute(window, wish, this::loadWishlist);
        });


        Button secretChatButton = new Button("Join Secret Chat");
        secretChatButton.getStyleClass().addAll(
                "btn", "btn-secondary"
        );
        secretChatButton.setMaxWidth(Double.MAX_VALUE);

        VBox actions = new VBox(
                8,
                contributeButton,
                secretChatButton
        );
        actions.getStyleClass().add("wish-body");

        if ("funded".equalsIgnoreCase(wish.getStatus())) {
            contributeButton.setDisable(true);
            contributeButton.setText("Fully Funded");
        }

        card.getChildren().addAll(
                photo,
                details,
                actions
        );

        return card;
    }

    private StackPane buildWishImage(String path) {
        double width = CARD_WIDTH - 2;

        StackPane box = new StackPane();
        box.setStyle("-fx-min-width: " + width + "; -fx-max-width: " + width + ";"
                + "-fx-min-height: " + PHOTO_HEIGHT + ";"
                + "-fx-max-height: " + PHOTO_HEIGHT + ";"
                + "-fx-background-color: white;"
                + "-fx-background-radius: 14 14 0 0;");

        Image img = loadImage(path, CARD_WIDTH);

        if (img != null) {
            ImageView imageView = new ImageView(img);
            imageView.setFitWidth(width - 24);
            imageView.setFitHeight(PHOTO_HEIGHT - 24);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            box.getChildren().add(imageView);
        }

        return box;
    }

    private Image loadImage(String imagePath, double size) {

        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }

        try {
            String url;

            if (imagePath.startsWith("http://")
                    || imagePath.startsWith("https://")) {

                url = imagePath;

            } else {

                String fileName = Paths.get(imagePath)
                        .getFileName().toString();

                Path sharedImage = Paths.get(
                        "\\\\DESKTOP-4RQ6PSJ\\images",
                        fileName
                );

                if (!Files.exists(sharedImage)) {
                    System.out.println("Image not found: " + sharedImage);
                    return null;
                }

                url = sharedImage.toUri().toString();
            }

            Image image = new Image(
                    url,
                    size * 2,
                    size * 2,
                    true,
                    true
            );

            if (image.isError()) {
                System.out.println("Could not load image: " + url);
                return null;
            }

            return image;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
