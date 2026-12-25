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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class EditWishDialogController implements Initializable {

    @FXML
    private VBox dialogCard;
    @FXML
    private Label dialogTitle;
    @FXML
    private Button closeButton;
    @FXML
    private Label dialogSubtitle;
    @FXML
    private TextField itemNameField;
    @FXML
    private ComboBox<String> categoryCombo;
    @FXML
    private TextField priceField;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;

    private Item currentItem;
    private boolean saved = false;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    public void setWishItem(Item item) {
        this.currentItem = item;
        if (item == null) {
            return;
        }

        if (itemNameField != null) {
            itemNameField.setText(item.getName());
        }
        if (priceField != null) {
            priceField.setText(String.valueOf((int) item.getPrice()));
        }
        if (categoryCombo != null && categoryCombo.getValue() == null && !categoryCombo.getItems().isEmpty()) {
            categoryCombo.getSelectionModel().selectFirst();
        }
    }

    public boolean isSaved() {
        return saved;
    }

    @FXML
    private void onClose(MouseEvent event) {
        saved = false;
        closeDialog();
    }

    @FXML
    private void onCancel(ActionEvent event) {
        saved = false;
        closeDialog();
    }

    @FXML
    private void onSave(ActionEvent event) {
        if (currentItem == null) {
            closeDialog();
            return;
        }

        String newName = itemNameField != null ? itemNameField.getText() : null;
        if (newName == null || newName.isBlank()) {
            if (dialogSubtitle != null) {
                dialogSubtitle.setText("Please enter an item name.");
            }
            return;
        }

        double newPrice;
        try {
            String rawPrice = priceField != null ? priceField.getText().trim() : "";
            newPrice = Double.parseDouble(rawPrice);
            if (newPrice < 0) {
                if (dialogSubtitle != null) {
                    dialogSubtitle.setText("Price cannot be negative.");
                }
                return;
            }
        } catch (NumberFormatException ex) {
            if (dialogSubtitle != null) {
                dialogSubtitle.setText("Please enter a valid number for price.");
            }
            return;
        }

        currentItem.setName(newName.trim());
        currentItem.setPrice(newPrice);

        if (saveButton != null) {
            saveButton.setDisable(true);
        }
        if (cancelButton != null) {
            cancelButton.setDisable(true);
        }
        if (closeButton != null) {
            closeButton.setDisable(true);
        }
        if (dialogSubtitle != null) {
            dialogSubtitle.setText("Saving changes...");
        }

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                WishService.updateItem(currentItem);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            saved = true;
            closeDialog();
        });

        task.setOnFailed(e -> {
            if (saveButton != null) {
                saveButton.setDisable(false);
            }
            if (cancelButton != null) {
                cancelButton.setDisable(false);
            }
            if (closeButton != null) {
                closeButton.setDisable(false);
            }
            Throwable ex = task.getException();
            if (dialogSubtitle != null) {
                dialogSubtitle.setText(
                        ex != null && ex.getMessage() != null && !ex.getMessage().isBlank()
                                ? ex.getMessage()
                                : "Failed to update item."
                );
            }
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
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