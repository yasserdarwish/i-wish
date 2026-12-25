/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.model.Response;
import com.iwish.service.FriendshipService;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
/**
 * FXML Controller class
 *
 * @author malak
 */
public class DeleteUserDialogController implements Initializable {


    @FXML
    private VBox dialogCard;

    @FXML
    private Label dialogTitle;

    @FXML
    private Label dialogSubtitle;

    @FXML
    private Button cancelButton;

    @FXML
    private Button deleteFriendButton;

    private String currentUsername;
    private String friendUsername;
    private Runnable onDeleted;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Close dialog when pressing Escape
        dialogCard.sceneProperty().addListener((obs, old, scene) -> {
            if (scene != null) {
                scene.setOnKeyPressed(e -> {
                    if (e.getCode() == KeyCode.ESCAPE) {
                        close();
                    }
                });
            }
        });
    }

    // Called after loading the FXML
    public void setFriend(String currentUsername,
            String friendUsername, Runnable onDeleted) {

        this.currentUsername = currentUsername;
        this.friendUsername = friendUsername;
        this.onDeleted = onDeleted;

        dialogSubtitle.setText(
                "\"" + friendUsername
                + "\" will be removed from your friends."
        );
    }

    @FXML
    private void onCancel() {
        close();
    }

    @FXML
    private void onDelete() {

        deleteFriendButton.setDisable(true);

       Task<Response> task
                = new javafx.concurrent.Task<>() {

            @Override
            protected Response call() throws Exception {

                return FriendshipService.removeFriend(
                        currentUsername,
                        friendUsername
                );
            }
        };

        task.setOnSucceeded(e -> {

            Response response = task.getValue();

            if (response != null && response.isSuccess()) {

                if (onDeleted != null) {
                    onDeleted.run();
                }

                close();

            } else {

                dialogSubtitle.setText(
                        response == null
                                ? "No response from server."
                                : response.getMessage()
                );

                dialogSubtitle.setStyle(
                        "-fx-text-fill: -danger-ink;"
                );

                deleteFriendButton.setDisable(false);
            }
        });

        task.setOnFailed(e -> {

            task.getException().printStackTrace();

            dialogSubtitle.setText("Could not remove friend.");
            dialogSubtitle.setStyle("-fx-text-fill: -danger-ink;");

            deleteFriendButton.setDisable(false);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void close() {
        Window window = dialogCard.getScene().getWindow();
        window.hide();
    }
}
