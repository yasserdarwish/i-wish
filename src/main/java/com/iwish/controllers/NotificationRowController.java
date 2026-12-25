package com.iwish.controllers;

import com.iwish.model.Notification;
import java.io.File;
import java.awt.Desktop;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class NotificationRowController {

    @FXML
    private Label titleLabel;
    @FXML
    private Label bodyLabel;
    @FXML
    private Label typeTag;
    @FXML
    private Button actionButton;

    private Notification data;

    public void setData(Notification n) {
        this.data = n;
        if (n == null) {
            return;
        }

        titleLabel.setText(n.getType() + " Notification");
        if (n.getType().equals("Contribution")) {
            typeTag.getStyleClass().setAll("tag", "tag-contribute");
        } else {
            typeTag.getStyleClass().setAll("tag", "tag-gift");
        }
        bodyLabel.setText(n.getText() == null ? "" : n.getText());
        typeTag.setText(n.getType());

        boolean hasAction = n.getType().equals("Gift");

        actionButton.setVisible(hasAction);
        actionButton.setManaged(hasAction);

        if (hasAction) {
            actionButton.setText("Open surprise");
            actionButton.setOnAction(e -> openVideo());
        }
    }

    private void openVideo() {
        try {
            File f = new File("C:\\Users\\mryas\\Desktop\\Meme.mp4");
            if (f.exists() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(f);
            } else {
                System.out.println("video not found: " + "C:\\Users\\mryas\\Desktop\\Meme.mp4");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Notification getData() {
        return data;
    }
}
