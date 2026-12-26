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
        
        if (n.getType().equals("Gift")){
            titleLabel.setText("Congratulaions");
            typeTag.getStyleClass().setAll("tag", "tag-gift");
        }else{
            titleLabel.setText("New Contribution");
            typeTag.getStyleClass().setAll("tag", "tag-contribute");
        }
        
        bodyLabel.setText(n.getText() == null ? "" : n.getText());
        typeTag.setText(n.getType());

        boolean hasAction = n.getVideoPath() != null && !n.getVideoPath().isBlank();

        actionButton.setVisible(hasAction);
        actionButton.setManaged(hasAction);

        if (hasAction) {
            actionButton.setText("Open Surprise");
            actionButton.setOnAction(e -> openVideo());
        }
    }

    private void openVideo() {
        try {
            File f = new File(data.getVideoPath());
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
