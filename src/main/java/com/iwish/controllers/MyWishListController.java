/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.effect.GaussianBlur;
import javafx.stage.Modality;
import javafx.stage.Stage;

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
    @FXML
    private VBox cardHeadphones;
    @FXML
    private Label titleHeadphones;
    @FXML
    private Label percentHeadphones;
    @FXML
    private ProgressBar progressHeadphones;
    @FXML
    private Button editHeadphones;
    @FXML
    private Button deleteHeadphones;
    @FXML
    private VBox cardBackpack;
    @FXML
    private Label titleBackpack;
    @FXML
    private Label percentBackpack;
    @FXML
    private ProgressBar progressBackpack;
    @FXML
    private Button editBackpack;
    @FXML
    private Button deleteBackpack;
    @FXML
    private VBox cardLamp;
    @FXML
    private Label titleLamp;
    @FXML
    private Label percentLamp;
    @FXML
    private ProgressBar progressLamp;
    @FXML
    private Button editLamp;
    @FXML
    private Button deleteLamp;
    @FXML
    private VBox cardBooks;
    @FXML
    private Label titleBooks;
    @FXML
    private Label percentBooks;
    @FXML
    private ProgressBar progressBooks;
    @FXML
    private Button editBooks;
    @FXML
    private Button deleteBooks;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    @FXML
    private void onAddItem(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/iwish/fxml/AddItemDialog.fxml")
            );

            Parent root = loader.load();

            // Get the current window
            Stage owner = (Stage) heroAddItemButton.getScene().getWindow();

            // Apply blur to the background
            Node background = owner.getScene().getRoot();

            GaussianBlur blur = new GaussianBlur(12);
            background.setEffect(blur);

            // Create dialog
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(owner);

            dialog.setScene(new Scene(root));
            dialog.setTitle("Find a new wish");
            dialog.setResizable(false);

            // Remove blur when dialog closes
            dialog.setOnHidden(e -> {
                background.setEffect(null);
            });

            dialog.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
