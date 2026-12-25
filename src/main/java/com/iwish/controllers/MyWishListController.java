/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.App;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
/**
 * FXML Controller class
 *
 * @author Yasser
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
    
    /**
     * Initializes the controller class.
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
        @Override
        protected List<Item> call() throws Exception {
            List<Integer> ids = WishService.getItemIds(currentUser.getUserName());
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
    };

    task.setOnSucceeded(e -> {
        List<Item> wishes = task.getValue();
        wishListFlow.getChildren().clear();
        itemCount.setText(wishes.size() + " items");

        for (Item item : wishes) {
            wishListFlow.getChildren().add(buildWishCard(item));
        }
    });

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
    VBox card = new VBox(8);
    card.setPrefWidth(260);
    card.getStyleClass().add("wish-card");

    StackPane imageBox = new StackPane();
    imageBox.setPrefHeight(140);
    imageBox.setStyle("-fx-background-color: #f1ecfb; -fx-background-radius: 12;");

    // لو عندك loadImage في نفس الكلاس أو انقلها كـ helper مشترك
    Label categoryBadge = new Label("Wish");
    categoryBadge.getStyleClass().add("tag");
    StackPane.setAlignment(categoryBadge, Pos.TOP_LEFT);

    StackPane topArea = new StackPane(imageBox, categoryBadge);

    Label title = new Label(item.getName());
    title.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

    Label price = new Label("$" + (int) item.getPrice() + " USD");

    ProgressBar progress = new ProgressBar(0.0);
    progress.setMaxWidth(Double.MAX_VALUE);

    Label percent = new Label("0%");

    Button editBtn = new Button("Edit");
    editBtn.setOnAction(e -> openEditDialog(item));

    Button deleteBtn = new Button("Delete");
    deleteBtn.setOnAction(e -> openDeleteDialog(item));

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    HBox actions = new HBox(8, editBtn, spacer, deleteBtn);

    card.getChildren().addAll(topArea, title, price, progress, percent, actions);
    return card;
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
    // TODO: load DeleteWishDialog.fxml and pass item
}
    

    }
