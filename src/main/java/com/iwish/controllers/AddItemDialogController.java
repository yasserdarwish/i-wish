/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.model.Item;
import com.iwish.model.Session;
import com.iwish.model.User;
import com.iwish.network.NetworkManager;
import com.iwish.service.ItemService;
import com.iwish.service.WishService;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author malak
 */
public class AddItemDialogController implements Initializable {

    @FXML
    private VBox dialogCard;
    @FXML
    private Label dialogTitle;
    @FXML
    private Button closeButton;
    @FXML
    private Label dialogSubtitle;
    @FXML
    private Label filterChip0;
    @FXML
    private Label statusLabel;
    @FXML
    private VBox itemGrid;

    /**
     * Initializes the controller class.
     */
    private final Set<Integer> addedItemIds = new HashSet<>();
    
    
    
    private boolean itemsModified = false;

public boolean isItemsModified() {
    return itemsModified;
}
    
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        System.out.println("AddItemDialogController initialized!");

        loadItemsInBackground();
    }

    @FXML
    private void onClose(ActionEvent event) {

        Stage stage =(Stage) closeButton.getScene().getWindow();
        stage.close();
    }
    
    

    private void loadItemsInBackground() {

        System.out.println("Starting item loading...");

        statusLabel.setText("Loading items...");
        itemGrid.getChildren().clear();

        Task<List<Item>> task = new Task<>() {

            @Override
            protected List<Item> call() throws Exception {

                
                System.out.println("Background thread started");

                System.out.println("Connecting to server...");

                NetworkManager.getInstance()
                        .connect("127.0.0.1", 5005);

                System.out.println("Connected successfully!");

                System.out.println("Requesting items...");

                
                
                
                
                List<Item> items = ItemService.getAllItems();

                System.out.println("Items received: " + items.size());
                
                
                //new code here
                
                
                User currentUser = Session.getCurrentUser();
List<Integer> existingIds = null;

if (currentUser != null && currentUser.getUserName() != null
        && !currentUser.getUserName().isBlank()) {
    existingIds = WishService.getItemIds(currentUser.getUserName());
}

final List<Integer> loadedIds = existingIds;
javafx.application.Platform.runLater(() -> {
    addedItemIds.clear();
    if (loadedIds != null) {
        addedItemIds.addAll(loadedIds);
    }
});
                
                
                
            //end of new code here
                return items;
            }
        };

        task.setOnRunning(event -> {
            System.out.println("Task is running");
            statusLabel.setText("Loading items...");
        });

        task.setOnSucceeded(event -> {

            System.out.println("Task succeeded!");

            List<Item> items = task.getValue();

            for (Item item : items) {
                itemGrid.getChildren().add(buildRows(item));
            }

            statusLabel.setText(
                    items.isEmpty()
                    ? "No items available."
                    : ""
            );
        });

        task.setOnFailed(event -> {

            Throwable error = task.getException();

            System.out.println("Task failed!");
            error.printStackTrace();

            statusLabel.setText(
                    "Could not load items. Check server connection."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


    /*
    private static class LoadResult {
    final List<Item> items;
    final List<Integer> addedIds;

    LoadResult(List<Item> items, List<Integer> addedIds) {
        this.items = items;
        this.addedIds = addedIds;
    }
}
    
    
    
    
    
    private void loadItemsInBackground() {
    System.out.println("Starting item loading...");

    statusLabel.setText("Loading items...");
    itemGrid.getChildren().clear();

    Task<LoadResult> task = new Task<>() {
        @Override
        protected LoadResult call() throws Exception {
            System.out.println("Background thread started");
            System.out.println("Connecting to server...");

            NetworkManager.getInstance().connect("127.0.0.1", 5005);

            System.out.println("Connected successfully!");
            System.out.println("Requesting items...");

            List<Item> items = ItemService.getAllItems();
            System.out.println("Items received: " + items.size());

            List<Integer> existingIds = java.util.Collections.emptyList();
            User currentUser = Session.getCurrentUser();
            if (currentUser != null && currentUser.getUserName() != null
                    && !currentUser.getUserName().isBlank()) {
                existingIds = WishService.getItemIds(currentUser.getUserName());
            }

            System.out.println("Existing wish item IDs: " + existingIds);
            return new LoadResult(items, existingIds);
        }
    };

    task.setOnRunning(event -> {
        System.out.println("Task is running");
        statusLabel.setText("Loading items...");
    });

    task.setOnSucceeded(event -> {
        System.out.println("Task succeeded!");

        LoadResult result = task.getValue();
        itemGrid.getChildren().clear();

        addedItemIds.clear();
        if (result.addedIds != null) {
            addedItemIds.addAll(result.addedIds);
        }

        for (Item item : result.items) {
            itemGrid.getChildren().add(buildRows(item));
        }

        statusLabel.setText(result.items.isEmpty() ? "No items available." : "");
    });

    task.setOnFailed(event -> {
        Throwable error = task.getException();
        System.out.println("Task failed!");
        if (error != null) {
            error.printStackTrace();
        }
        statusLabel.setText("Could not load items. Check server connection.");
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}
    
    
    
    
    
    
    */
    
    
    
    
    
    
    
    
    
    

    private void handleAddItem(Item item, HBox card, Button addButton) {
    User currentUser = Session.getCurrentUser();
    if (currentUser == null) {
        statusLabel.setText("Please sign in again before adding items.");
        return;
    }

    addButton.setDisable(true);
    statusLabel.setText("Adding " + item.getName() + "...");

    Task<Void> addTask = new Task<>() {
        @Override
        protected Void call() throws Exception {
            WishService.addItem(currentUser.getUserName(), item.getId());
            return null;
        }
    };

    addTask.setOnSucceeded(event -> {
        itemsModified = true;
        addedItemIds.add(item.getId());
        statusLabel.setText("Added " + item.getName() + ".");

        int idx = card.getChildren().indexOf(addButton);
        if (idx >= 0) {
            Label addedLabel = new Label("Added");
            addedLabel.getStyleClass().addAll("tag", "tag-buyer");
            card.getChildren().set(idx, addedLabel);
        }
    });

    addTask.setOnFailed(event -> {
        addButton.setDisable(false);
        Throwable error = addTask.getException();
        statusLabel.setText(
                (error != null && error.getMessage() != null)
                        ? error.getMessage()
                        : "Failed to add item."
        );
    });

    Thread thread = new Thread(addTask);
    thread.setDaemon(true);
    thread.start();
}
        // To Do add to wish list
    

    private boolean isItemAdded(Item item) {
        // To Do check if added to wish list
        return item != null && addedItemIds.contains(item.getId());
       // return true;
    }

    // ---------- HELPERS ----------
    private Button iconButton(String iconClass, String variantClass) {
        Region icon = new Region();
        icon.getStyleClass().addAll("icon", iconClass);

        Button b = new Button();
        b.setGraphic(icon);
        b.getStyleClass().addAll("btn", variantClass);
        return b;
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

            Path sharedImage = (Path) Paths.get(
                    "\\\\DESKTOP-4RQ6PSJ\\images",
                    fileName
            );

            if (!Files.exists(sharedImage)) {
                System.out.println(
                        "Image not found: " + sharedImage
                );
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

    private HBox buildRows(Item item) {
        Region thumbnail = buildThumb(item.getImage());

        Label name = new Label(item.getName());
        name.getStyleClass().add("item-row-name");

        Label price = new Label("$" + (int) item.getPrice());
        price.getStyleClass().add("item-row-price");

        VBox details = new VBox(2, name, price);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox card = new HBox(12, thumbnail, details, spacer);

        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("item-row");

        if (isItemAdded(item)) {

            // Already in wishlist
            Label addedLabel = new Label("Added");
            addedLabel.getStyleClass().addAll("tag", "tag-buyer");

            card.getChildren().add(addedLabel);

        } else {

            // Not in wishlist
            Button addButton = iconButton("icon-plus", "btn-ghost");

            addButton.setOnAction(event -> {
                handleAddItem(item, card, addButton);
            });
/////////////////
            card.getChildren().add(addButton);
        }

        return card;
    }

    private StackPane buildThumb(String path) {
        final double SIZE = 44;

        StackPane box = new StackPane();
        box.setMinSize(SIZE, SIZE);
        box.setPrefSize(SIZE, SIZE);
        box.setMaxSize(SIZE, SIZE);
        box.setStyle("-fx-background-color: #f1ecfb; -fx-background-radius: 10;");

        Image img = loadImage(path, SIZE);
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(SIZE);
            iv.setFitHeight(SIZE);
            iv.setPreserveRatio(true);

            Rectangle clip = new Rectangle(SIZE, SIZE);
            clip.setArcWidth(20);
            clip.setArcHeight(20);
            box.setClip(clip);

            box.getChildren().add(iv);
            img.errorProperty().addListener((o, was, isError) -> {
                if (isError) {
                    box.getChildren().clear();
                }
            });

        }
        if (img != null && img.isError()) {
            return box;
        }
        return box;
    }
}
