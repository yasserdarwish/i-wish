package com.iwish.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class NotificationRowController {

    @FXML private Label newTag;
    @FXML private Label titleLabel;
    @FXML private Label bodyLabel;
    @FXML private Button dismissButton;
    @FXML private Button actionButton;

    private Runnable onDismiss;
    private Runnable onAction;

    @FXML
    private void initialize() {
        dismissButton.setOnAction(e -> { if (onDismiss != null) onDismiss.run(); });
        actionButton.setOnAction(e -> { if (onAction != null) onAction.run(); });
    }

    public void setData(String title, String body, boolean isNew,
                        String actionText, Runnable onDismiss, Runnable onAction) {
        this.onDismiss = onDismiss;
        this.onAction = onAction;

        titleLabel.setText(title);
        bodyLabel.setText(body);

        newTag.setVisible(isNew);
        newTag.setManaged(isNew);

        boolean hasAction = actionText != null && !actionText.isEmpty();
        actionButton.setText(hasAction ? actionText : "");
        actionButton.setVisible(hasAction);
        actionButton.setManaged(hasAction);
    }
}
