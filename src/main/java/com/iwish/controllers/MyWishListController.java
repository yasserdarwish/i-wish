package com.iwish.controllers;

import com.iwish.App;
import com.iwish.model.Item;
import com.iwish.model.Wish;
import com.iwish.service.WishService;
import com.iwish.util.Session;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * FXML Controller class
 *
 * @author malak
 */
public class MyWishListController implements Initializable {

    private static final double CARD_WIDTH = 240;
    private static final double PHOTO_HEIGHT = 170;

    @FXML
    private Label topAvatar;
    @FXML
    private Label itemCount;
    @FXML
    private Label statusLabel;
    @FXML
    private ComboBox<String> sortCombo;
    @FXML
    private FlowPane wishListFlow;

    // Wishes in the order the server sent them
    private List<Wish> allWishes = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        String username = Session.getUsername();

        if (username == null || username.isBlank()) {
            itemCount.setText("0 items");
            statusLabel.setText("Please sign in to see your wishes.");
            return;
        }

        topAvatar.setText(Session.getInitials());
        sortCombo.setOnAction(event -> showWishes());
        loadWishlist();
    }

    @FXML
    private void onAddItem(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/iwish/fxml/AddItemDialog.fxml"));

            Parent root = loader.load();

            AddItemDialogController dialog = loader.getController();

            Window owner = wishListFlow.getScene().getWindow();

            Stage stage = new Stage(StageStyle.TRANSPARENT);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(owner);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);

            // Cover the app window once the dialog is shown
            stage.setOnShown(e -> {
                Scene ownerScene = owner.getScene();

                stage.setX(owner.getX() + ownerScene.getX());
                stage.setY(owner.getY() + ownerScene.getY());
                stage.setWidth(ownerScene.getWidth());
                stage.setHeight(ownerScene.getHeight());
            });

            stage.showAndWait();
            loadWishlist();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadWishlist() {
        String username = Session.getUsername();

        statusLabel.setText("Loading wishlist...");
        itemCount.setText("");
        wishListFlow.getChildren().clear();

        Task<List<Wish>> task = new Task<>() {
            @Override
            protected List<Wish> call() throws Exception {
                return WishService.getMyWishes(username);
            }
        };

        task.setOnSucceeded(event -> {
            allWishes = task.getValue();
            showWishes();
        });

        task.setOnFailed(event -> {
            task.getException().printStackTrace();
            statusLabel.setText("Could not load wishlist. Check server connection.");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // Sorts the loaded wishes and redraws the cards (no server call)
    private void showWishes() {
        List<Wish> sorted = new ArrayList<>(allWishes);
        Comparator<Wish> byPrice
                = Comparator.comparingDouble(w -> w.getItem().getPrice());

        switch (sortCombo.getValue()) {
            case "Price: low to high":
                sorted.sort(byPrice);
                break;
            case "Price: high to low":
                sorted.sort(byPrice.reversed());
                break;
            case "Progress": // To Do
                break;
            default:
                break;
        }

        wishListFlow.getChildren().clear();

        for (Wish wish : sorted) {
            wishListFlow.getChildren().add(buildWishCard(wish));
        }

        int count = sorted.size();
        itemCount.setText(count + (count == 1 ? " item" : " items"));
        statusLabel.setText(count == 0 ? "You haven't added any wishes yet." : "");
    }

    private double progressOf(Wish wish) {
        double total = wish.getItem().getPrice();
        return total > 0 ? Math.min(wish.getCollectedAmount() / total, 1.0) : 0;
    }

    private VBox buildWishCard(Wish wish) {
        Item item = wish.getItem();
        double total = item.getPrice();
        double collected = wish.getCollectedAmount();
        double progress = progressOf(wish);

        VBox card = new VBox();
        card.getStyleClass().add("wish-card");
        // Inline style wins over the CSS file, so every card has this width
        card.setStyle("-fx-min-width: " + CARD_WIDTH + ";"
                + "-fx-pref-width: " + CARD_WIDTH + ";"
                + "-fx-max-width: " + CARD_WIDTH + ";");

        StackPane photo = buildWishImage(item.getImage());

        Label name = new Label(item.getName());
        name.getStyleClass().add("wish-title");
        name.setWrapText(true);
        // Always room for two lines, so short and long names match
        name.setMinHeight(52);
        name.setPrefHeight(52);
        name.setMaxHeight(52);

        Label price = new Label(String.format("$%.0f", total));
        price.getStyleClass().add("wish-price-strong");

        Label collectedLabel = new Label(
                String.format("$%.0f of $%.0f", collected, total));
        collectedLabel.getStyleClass().add("wish-price");

        Label percentLabel = new Label(String.format("%.0f%%", progress * 100));
        percentLabel.getStyleClass().add("wish-percent");

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox progressInfo = new HBox(4, collectedLabel, gap, percentLabel);

        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.getStyleClass().add("progress-bar");

        if (progress >= 1.0) {
            percentLabel.getStyleClass().add("wish-percent-done");
            progressBar.getStyleClass().add("progress-done");
        }

        VBox body = new VBox(8, name, price, progressInfo, progressBar);
        body.getStyleClass().add("wish-body");

        Button deleteButton = new Button("Delete");

        deleteButton.setGraphic(icon("icon-trash"));
        deleteButton.setStyle(
                "-fx-background-color: #E53935;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 8px 16px;"
                + "-fx-background-radius: 8px;"
                + "-fx-cursor: hand;"
                + "-fx-graphic-text-gap: 8px;"
        );

        deleteButton.setOnAction(event -> onDeleteWish(wish));

        Region footGap = new Region();
        HBox.setHgrow(footGap, Priority.ALWAYS);
        HBox foot = new HBox(footGap, deleteButton);
        foot.getStyleClass().add("wish-foot");

        card.getChildren().addAll(photo, body, foot);
        return card;
    }

    private Region icon(String iconClass) {
        Region region = new Region();
        region.getStyleClass().addAll("icon", iconClass, "icon-sm");
        return region;
    }

    private void onDeleteWish(Wish wish) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/iwish/fxml/DeleteWishDialog.fxml"));

            Parent root = loader.load();

            DeleteWishDialogController dialog = loader.getController();
            dialog.setItemName(wish.getItem());

            Window owner = wishListFlow.getScene().getWindow();

            Stage stage = new Stage(StageStyle.TRANSPARENT);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(owner);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);

            // Cover the app window once the dialog is shown
            stage.setOnShown(e -> {
                Scene ownerScene = owner.getScene();

                stage.setX(owner.getX() + ownerScene.getX());
                stage.setY(owner.getY() + ownerScene.getY());
                stage.setWidth(ownerScene.getWidth());
                stage.setHeight(ownerScene.getHeight());
            });

            stage.showAndWait();
            loadWishlist();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private StackPane buildWishImage(String path) {
        double width = CARD_WIDTH - 2; // leaves the card border visible

        StackPane box = new StackPane();
        box.setStyle("-fx-min-width: " + width + "; -fx-max-width: " + width + ";"
                + "-fx-min-height: " + PHOTO_HEIGHT + ";"
                + "-fx-max-height: " + PHOTO_HEIGHT + ";"
                + "-fx-background-color: white;"
                + "-fx-background-radius: 14 14 0 0;");

        Image img = loadImage(path, CARD_WIDTH);

        if (img != null) {
            ImageView imageView = new ImageView(img);
            // Fit inside the box with a margin, without stretching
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

            if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                url = imagePath;
            } else {
                String fileName = Paths.get(imagePath).getFileName().toString();
                Path sharedImage = Paths.get("\\\\DESKTOP-4RQ6PSJ\\images", fileName);

                if (!Files.exists(sharedImage)) {
                    System.out.println("Image not found: " + sharedImage);
                    return null;
                }

                url = sharedImage.toUri().toString();
            }

            Image image = new Image(url, size * 2, size * 2, true, true);
            return image.isError() ? null : image;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
