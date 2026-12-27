package com.iwish.controllers;

import com.iwish.App;
import com.iwish.model.Notification;
import java.io.File;
import java.awt.Desktop;
import java.io.IOException;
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
            titleLabel.setText("Congratulations");
            typeTag.getStyleClass().setAll("tag", "tag-gift");
        }else if (n.getType().equals("Contribution")){
            titleLabel.setText("New Contribution");
            typeTag.getStyleClass().setAll("tag", "tag-contribute");
        }else {
            titleLabel.setText("Contribution Refund");
            typeTag.getStyleClass().setAll("tag", "tag-refund");
        }
        
        bodyLabel.setText(n.getText() == null ? "" : n.getText());
        typeTag.setText(n.getType());

        boolean hasAction = n.getVideoPath() != null && !n.getVideoPath().isBlank();

        actionButton.setVisible(hasAction);
        actionButton.setManaged(hasAction);

        if (hasAction) {
            actionButton.setText("Open Surprise");
            actionButton.setOnAction(e -> openSurprise(n));
        }
    }
    
    private void openSurprise(Notification n) {
        try {
            SurpriseController.open(n.getWishId(), n.getItemName());
        } catch (IOException ex) {
            System.getLogger(NotificationsController.class.getName())
                    .log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }


//    private void openVideo() {
//        SurpriseController.open(0, itemName);
//        try {
//            App.setRoot("fxml/Surprise");
////        try {
////            File f = new File(data.getVideoPath());
////            if (f.exists() && Desktop.isDesktopSupported()) {
////                Desktop.getDesktop().open(f);
////            } else {
////                System.out.println("video not found: " + "C:\\Users\\mryas\\Desktop\\Meme.mp4");
////            }
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
//        } catch (IOException ex) {
//            System.getLogger(NotificationRowController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
//        }
//    }

    public Notification getData() {
        return data;
    }
}
