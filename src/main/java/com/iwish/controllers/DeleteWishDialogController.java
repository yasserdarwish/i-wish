/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.model.Item;
import com.iwish.service.WishService;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class DeleteWishDialogController implements Initializable {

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
    private Button removeButton;

    private Item currentItem;
    private String username;
    private boolean deleted = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    public void setWishItem(Item item, String username) {
        this.currentItem = item;
        this.username = username;

        if (dialogSubtitle != null) {
            if (item != null && item.getName() != null && !item.getName().isBlank()) {
                dialogSubtitle.setText("“" + item.getName().trim() + "” will be removed from your wish list.");
            } else {
                dialogSubtitle.setText("This item will be removed from your wish list.");
            }
        }
    }

    public boolean isDeleted() {
        return deleted;
    }

    @FXML
    private void onClose(MouseEvent event) {
        deleted = false;
        closeDialog();
    }

    @FXML
    private void onCancel(ActionEvent event) {
        deleted = false;
        closeDialog();
    }

    @FXML
    private void onRemove(ActionEvent event) {
        if (currentItem == null || username == null || username.isBlank()) {
            closeDialog();
            return;
        }

        setButtonsDisabled(true);
        if (dialogSubtitle != null) {
            dialogSubtitle.setText("Removing item from your wish list...");
        }

        final int itemId = currentItem.getId();
        final String currentUser = username;

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                WishService.removeItem(currentUser, itemId);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            deleted = true;
            closeDialog();
        });

        task.setOnFailed(e -> {
            setButtonsDisabled(false);
            Throwable ex = task.getException();
            if (dialogSubtitle != null) {
                dialogSubtitle.setText(
                        ex != null && ex.getMessage() != null && !ex.getMessage().isBlank()
                                ? ex.getMessage()
                                : "Failed to remove item."
                );
            }
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private void setButtonsDisabled(boolean disabled) {
        if (removeButton != null) {
            removeButton.setDisable(disabled);
        }
        if (cancelButton != null) {
            cancelButton.setDisable(disabled);
        }
        if (closeButton != null) {
            closeButton.setDisable(disabled);
        }
    }

    private void closeDialog() {
        Stage stage = null;
        if (dialogCard != null && dialogCard.getScene() != null) {
            stage = (Stage) dialogCard.getScene().getWindow();
        } else if (closeButton != null && closeButton.getScene() != null) {
            stage = (Stage) closeButton.getScene().getWindow();
        } else if (cancelButton != null && cancelButton.getScene() != null) {
            stage = (Stage) cancelButton.getScene().getWindow();
        }
        if (stage != null) {
            stage.close();
        }
    }
}