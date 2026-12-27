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
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class SignOutDialogController implements Initializable {

    @FXML
    private VBox dialogCard;
    @FXML
    private Label dialogTitle;
    @FXML
    private Button closeButton;
    @FXML
    private Label dialogSubtitle;
    @FXML
    private Button cancelButton;
    @FXML
    private Button signOutButton;

    private boolean confirmed;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        closeButton.setOnAction(e -> close());
        cancelButton.setOnAction(e -> close());
        signOutButton.setOnAction(e -> {
            confirmed = true;
            close();
        });
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    private void close() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }




}
