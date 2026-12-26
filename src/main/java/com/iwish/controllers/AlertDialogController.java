/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.controllers;

/**
 *
 * @author malak
 */
import java.io.IOException;
import java.io.UncheckedIOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

public class AlertDialogController {

    private static final String FXML_PATH = "/com/iwish/fxml/AlertDialog.fxml";

    @FXML private VBox dialogCard;
    @FXML private Label dialogTitle;
    @FXML private Label dialogSubtitle;
    @FXML private Button okButton;

    public static void showSuccess(Window owner, String title, String message) {
        show(owner, "success", title, message, "Continue");
    }

    public static void showError(Window owner, String title, String message) {
        show(owner, "error", title, message, "OK");
    }

    private static void show(Window owner, String type, String title,
                             String message, String buttonText) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    AlertDialogController.class.getResource(FXML_PATH));
            Parent root = loader.load();

            AlertDialogController controller = loader.getController();
            controller.dialogCard.getStyleClass().add(type);
            controller.dialogTitle.setText(title);
            controller.dialogSubtitle.setText(message);
            controller.okButton.setText(buttonText);

            Stage stage = new Stage(StageStyle.TRANSPARENT);
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);

            Scene ownerScene = owner.getScene();
            Scene scene = new Scene(root, ownerScene.getWidth(), ownerScene.getHeight());
            scene.setFill(Color.TRANSPARENT);
            scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    stage.close();
                }
            });

            stage.setScene(scene);
            // place the overlay exactly over the owner's content
            stage.setX(owner.getX() + ownerScene.getX());
            stage.setY(owner.getY() + ownerScene.getY());
            stage.showAndWait();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @FXML
    private void onClose() {
        ((Stage) dialogCard.getScene().getWindow()).close();
    }
}
