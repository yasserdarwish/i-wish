package com.iwish.controllers;

import com.iwish.helper.Dialog;
import com.iwish.model.Response;
import com.iwish.model.Wish;
import com.iwish.service.ContributionService;
import com.iwish.util.Session;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class ContributeDialogController implements Initializable {

    @FXML
    private VBox dialogCard;
    @FXML
    private Label dialogTitle;
    @FXML
    private Button closeButton;
    @FXML
    private Label dialogSubtitle;
    @FXML
    private Label remainingAmountLabel;
    @FXML
    private TextField amountField;
    @FXML
    private Label amountError;
    @FXML
    private Button quick5Button;
    @FXML
    private Button quick10Button;
    @FXML
    private Button quick25Button;
    @FXML
    private Button fillBalanceButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button contributeButton;

    private Stage owner;
    private Wish wish;
    private double remaining;
    private Runnable onContributed;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        amountField.setText("0.00");
        hideError();

        quick5Button.setOnAction(e -> setAmount(5));
        quick10Button.setOnAction(e -> setAmount(10));
        quick25Button.setOnAction(e -> setAmount(25));
        fillBalanceButton.setOnAction(e -> setAmount(remaining));
        cancelButton.setOnAction(e -> closeDialog());
        closeButton.setOnAction(e -> closeDialog());
        contributeButton.setOnAction(e -> submit());

        // only digits and up to two decimals
        amountField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d{0,2})?")) {
                amountField.setText(oldValue);
            }
        });
    }

    public void init(Stage owner, Wish wish, Runnable onContributed) {
        this.owner = owner;
        this.wish = wish;
        this.onContributed = onContributed;

        double price = wish.getItem().getPrice();
        this.remaining = Math.max(price - wish.getCollectedAmount(), 0);

        dialogTitle.setText("Chip in for " + wish.getItem().getName());
        dialogSubtitle.setText("Help make " + wish.getItem().getName() + " a reality.");
        remainingAmountLabel.setText(String.format("$%.0f", remaining));
    }

    private void setAmount(double value) {
        amountField.setText(String.format("%.2f", Math.max(value, 0)));
        hideError();
    }

    private void submit() {
        hideError();

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Enter a valid amount");
            return;
        }

        if (amount <= 0) {
            showError("Enter an amount greater than zero");
            return;
        }

        if (amount > remaining + 0.0001) {
            showError(String.format("Only $%.2f is still needed", remaining));
            return;
        }

        contributeButton.setDisable(true);
        contributeButton.setText("Sending...");

        final double finalAmount = amount;

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() throws Exception {
                return ContributionService.contribute(
                        Session.getUsername(), wish.getId(), finalAmount);
            }
        };

        task.setOnSucceeded(event -> {
            Response response = task.getValue();
            closeDialog();

            if (onContributed != null) {
                onContributed.run();
            }

            Dialog.showContributionSuccess(owner, response.getMessage());
        });

        task.setOnFailed(event -> {
            contributeButton.setDisable(false);
            contributeButton.setText("Contribute");

            Throwable ex = task.getException();
            String message = ex == null || ex.getMessage() == null
                    ? "Could not save your contribution"
                    : ex.getMessage();

            showError(message);
        });

        Thread thread = new Thread(task, "contribute");
        thread.setDaemon(true);
        thread.start();
    }

    private void showError(String message) {
        amountError.setText(message);
        amountError.setVisible(true);
        amountError.setManaged(true);
    }

    private void hideError() {
        amountError.setVisible(false);
        amountError.setManaged(false);
    }

    private void closeDialog() {
        Stage stage = (Stage) dialogCard.getScene().getWindow();
        stage.close();
    }
}
