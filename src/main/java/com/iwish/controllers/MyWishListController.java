/*
- Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
- Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.App;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import com.iwish.model.Item;
import com.iwish.model.Session;
import com.iwish.model.User;
import com.iwish.service.ItemService;
import com.iwish.service.WishService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

/**
 * - FXML Controller class
 *
 * - @author Yasser
 */
public class MyWishListController implements Initializable {

    @FXML
    private Label topbarTitle;
    @FXML
    private StackPane bellButton;
    @FXML
    private Label topAvatar;
    @FXML
    private ScrollPane contentScroll;
    @FXML
    private StackPane heroBanner;
    @FXML
    private Label heroTitle;
    @FXML
    private Label heroBody;
    @FXML
    private Button heroAddItemButton;
    @FXML
    private Label pageTitle;
    @FXML
    private Label itemCount;
    @FXML
    private ComboBox<?> sortCombo;
    @FXML
    private Label chip0;
    @FXML
    private Label chip1;
    @FXML
    private Label chip2;
    @FXML
    private Label chip3;
    @FXML
    private Label chip4;
    @FXML
    private FlowPane wishListFlow;

    private Map<Integer, Double> collectedAmounts = Collections.emptyMap();

    /**
     * - Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        loadWishes();
    }

    @FXML
    private void handleAddItem(ActionEvent event) {

//        try {
        /*   FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/iwish/fxml/AddItemDialog.fxml"));
        Parent root = loader.load();

        Stage dialogStage = new Stage();
        dialogStage.setTitle("Add Item");
        dialogStage.initModality(Modality.APPLICATION_MODAL); 
        dialogStage.setScene(new Scene(root));
        dialogStage.showAndWait();
         */
//                    App.setRoot("fxml/AddItemDialog");
        // loadWishes();
//    } catch (IOException ex) {
//            System.getLogger(SignInController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
//    }
//    }
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/iwish/fxml/AddItemDialog.fxml"));
            Parent dialogRoot = loader.load();

            AddItemDialogController controller = loader.getController();

            Stage ownerStage = (Stage) heroAddItemButton.getScene().getWindow();

            Stage dialogStage = new Stage();
            dialogStage.initOwner(ownerStage);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(dialogRoot);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

            dialogStage.setScene(scene);
            dialogStage.setWidth(ownerStage.getWidth());
            dialogStage.setHeight(ownerStage.getHeight());
            dialogStage.setX(ownerStage.getX());
            dialogStage.setY(ownerStage.getY());

            dialogStage.showAndWait();

            if (controller != null && controller.isItemsModified()) {
                loadWishes();
            }

            // loadWishes();
        } catch (IOException ex) {
            System.getLogger(MyWishListController.class.getName())
                    .log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private void loadWishes() {
        User currentUser = Session.getCurrentUser();
        if (currentUser == null || currentUser.getUserName() == null
                || currentUser.getUserName().isBlank()) {
            return;
        }

        itemCount.setText("Loading...");
        wishListFlow.getChildren().clear();

        Task<List<Item>> task = new Task<>() {
            private Map<Integer, Double> fetchedAmounts = Collections.emptyMap();

            @Override
            protected List<Item> call() throws Exception {
//                List<Integer> ids = WishService.getItemIds(currentUser.getUserName());
//                fetchedAmounts = WishService.getCollectedAmounts(currentUser.getUserName());

                WishService.WishlistData wishData = WishService.getWishlistData(currentUser.getUserName());
                List<Integer> ids = wishData.itemIds;
                fetchedAmounts = wishData.collectedAmounts;

                List<Item> allItems = ItemService.getAllItems();

                Set<Integer> idSet = new HashSet<>(ids != null ? ids : List.of());
                List<Item> myWishes = new ArrayList<>();
                if (allItems != null) {
                    for (Item item : allItems) {
                        if (idSet.contains(item.getId())) {
                            myWishes.add(item);
                        }
                    }
                }
                return myWishes;
            }

            @Override
            protected void succeeded() {
                collectedAmounts = fetchedAmounts != null ? fetchedAmounts : Collections.emptyMap();
                List<Item> wishes = getValue();
                wishListFlow.getChildren().clear();
                itemCount.setText(wishes.size() + " items");

                for (Item item : wishes) {
                    wishListFlow.getChildren().add(buildWishCard(item));
                }
            }
        };

        task.setOnFailed(e -> {
            itemCount.setText("0 items");
            Throwable err = task.getException();
            if (err != null) {
                err.printStackTrace();
            }
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private VBox buildWishCard(Item item) {
        VBox card = new VBox(10);
        card.setPrefWidth(260);

        card.setUserData(item.getId());

        card.getStyleClass().add("wish-card");

        // 1. Image + badge
        StackPane topArea = new StackPane();
        topArea.setPrefHeight(140);
        topArea.setStyle("-fx-background-color: #f1ecfb; -fx-background-radius: 12;");

        Image img = loadWishImage(item.getImage(), 260, 140);
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(260);
            iv.setFitHeight(140);
            iv.setPreserveRatio(false);

            Rectangle clip = new Rectangle(260, 140);
            clip.setArcWidth(24);
            clip.setArcHeight(24);
            iv.setClip(clip);
            topArea.getChildren().add(iv);
        }

        Label categoryBadge = new Label("Wish");
        categoryBadge.getStyleClass().addAll("tag", "wish-badge");
        StackPane.setAlignment(categoryBadge, Pos.TOP_LEFT);
        StackPane.setMargin(categoryBadge, new Insets(8, 0, 0, 8));
        topArea.getChildren().add(categoryBadge);

        // 2. Title & price
        Label title = new Label(item.getName());
        title.getStyleClass().add("wish-title");
        title.setWrapText(true);

        int priceInt = (int) item.getPrice();
        Label priceStrong = new Label("$" + priceInt);
        priceStrong.getStyleClass().add("wish-price-strong");
        Label usdLabel = new Label("USD");
        usdLabel.getStyleClass().add("wish-price");
        HBox priceRow = new HBox(4, priceStrong, usdLabel);
        priceRow.setAlignment(Pos.BASELINE_LEFT);

        // 3. Collected amount & progress
        double collected = collectedAmounts.getOrDefault(item.getId(), 0.0);
        double ratio = priceInt > 0 ? Math.min(1.0, collected / priceInt) : 0.0;
        int pct = (int) Math.round(ratio * 100);

        Label collectedLbl = new Label("$" + (int) collected);
        collectedLbl.getStyleClass().add("wish-price-strong");
        Label ofLbl = new Label("of $" + priceInt);
        ofLbl.getStyleClass().add("wish-price");

        Region progressSpacer = new Region();
        HBox.setHgrow(progressSpacer, Priority.ALWAYS);

        Label percent = new Label(pct + "%");
        percent.getStyleClass().add("wish-percent");
        if (pct >= 100) {
            percent.getStyleClass().add("wish-percent-done");
        }

        HBox progressMeta = new HBox(4, collectedLbl, ofLbl, progressSpacer, percent);
        progressMeta.setAlignment(Pos.BASELINE_LEFT);

        ProgressBar progress = new ProgressBar(ratio);
        progress.setMaxWidth(Double.MAX_VALUE);
        progress.getStyleClass().add("progress-bar");
        if (pct >= 100) {
            progress.getStyleClass().add("progress-done");
        }

        // 4. Edit & Delete actions
        Button editBtn = iconButton("icon-pencil", "wish-edit");
        editBtn.setText("Edit");
        editBtn.setContentDisplay(ContentDisplay.LEFT);
        editBtn.setOnAction(e -> openEditDialog(item));

        Button deleteBtn = iconButton("icon-trash", "wish-trash");
        deleteBtn.setOnAction(e -> openDeleteDialog(item));

        Region actionSpacer = new Region();
        HBox.setHgrow(actionSpacer, Priority.ALWAYS);

        HBox actions = new HBox(8, editBtn, actionSpacer, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.getStyleClass().add("wish-foot");

        card.getChildren().addAll(topArea, title, priceRow, progressMeta, progress, actions);
        return card;
    }

    private Button iconButton(String iconClass, String styleClass) {
        Region icon = new Region();
        icon.getStyleClass().addAll("icon", iconClass, "icon-sm");

        Button b = new Button();
        b.setGraphic(icon);
        b.getStyleClass().add(styleClass);
        return b;
    }

    private Image loadWishImage(String imagePath, double width, double height) {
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
                    return null;
                }
                url = sharedImage.toUri().toString();
            }
            Image img = new Image(url, width * 2, height * 2, true, true);
            return img.isError() ? null : img;
        } catch (Exception e) {
            return null;
        }
    }

    private void openEditDialog(Item item) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/iwish/fxml/EditWishDialog.fxml"));
            Parent dialogRoot = loader.load();

            EditWishDialogController controller = loader.getController();
            controller.setWishItem(item);

            Stage ownerStage = (Stage) wishListFlow.getScene().getWindow();

            Stage dialogStage = new Stage();
            dialogStage.initOwner(ownerStage);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(dialogRoot);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

            dialogStage.setScene(scene);
            dialogStage.setWidth(ownerStage.getWidth());
            dialogStage.setHeight(ownerStage.getHeight());
            dialogStage.setX(ownerStage.getX());
            dialogStage.setY(ownerStage.getY());

            dialogStage.showAndWait();

            if (controller.isSaved()) {
                loadWishes();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void openDeleteDialog(Item item) {
        if (item == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/iwish/fxml/DeleteWishDialog.fxml"));
            Parent dialogRoot = loader.load();

            DeleteWishDialogController controller = loader.getController();
            User currentUser = Session.getCurrentUser();
            if (currentUser == null || currentUser.getUserName() == null
                    || currentUser.getUserName().isBlank()) {
                return;
            }
            controller.setWishItem(item, currentUser.getUserName());
            Stage ownerStage = (Stage) wishListFlow.getScene().getWindow();

            Stage dialogStage = new Stage();
            dialogStage.initOwner(ownerStage);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(dialogRoot);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

            dialogStage.setScene(scene);
            dialogStage.setWidth(ownerStage.getWidth());
            dialogStage.setHeight(ownerStage.getHeight());
            dialogStage.setX(ownerStage.getX());
            dialogStage.setY(ownerStage.getY());

            dialogStage.showAndWait();

//            if (controller.isDeleted()) {
//                loadWishes();
//            }
            if (controller.isDeleted()) {
                wishListFlow.getChildren().removeIf(
                        node -> Integer.valueOf(item.getId()).equals(node.getUserData())
                );
                int remaining = wishListFlow.getChildren().size();
                itemCount.setText(remaining + (remaining == 1 ? " item" : " items"));
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

}
