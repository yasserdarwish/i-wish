/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.model.Item;
import com.iwish.model.Response;
import com.iwish.service.WishService;
import com.iwish.util.Session;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class DeleteWishDialogController {

    @FXML
    private VBox dialogCard;
    @FXML
    private Label dialogSubtitle;
    
    private Item item;


    public void setItemName(Item item) {
        dialogSubtitle.setText(
                "“" + item.getName() + "” will be removed from your wish list.");
        this.item = item;
    }

    @FXML
    private void onCancel() {
        close();
    }

    @FXML
    private void onRemove() {
         Task<Response> task = new Task<>() {

            @Override
            protected Response call() throws Exception {
                return WishService.removeItem(Session.getUsername(),item.getId());
            }
        };

        task.setOnSucceeded(event -> {
            close();
        });

        task.setOnFailed(event -> {
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
        close();
    }

    private void close() {
        Stage stage = (Stage) dialogCard.getScene().getWindow();
        stage.close();
    }
    
}
