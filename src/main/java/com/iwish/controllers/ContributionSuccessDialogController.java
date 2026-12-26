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
public class ContributionSuccessDialogController implements Initializable {

    @FXML
    private VBox dialogCard;
    @FXML
    private Label dialogTitle;
    @FXML
    private Button closeButton;
    @FXML
    private Label successMessage;
    @FXML
    private Button doneButton;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        doneButton.setOnAction(e -> closeDialog());
        closeButton.setOnAction(e -> closeDialog());
    }

    public void setMessage(String message) {
        successMessage.setText(message);
    }

    private void closeDialog() {
        Stage stage = (Stage) dialogCard.getScene().getWindow();
        stage.close();
    }
}
