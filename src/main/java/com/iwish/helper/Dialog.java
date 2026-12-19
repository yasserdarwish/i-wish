/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.helper;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 *
 * @author Yasser
 */
public class Dialog {

    public void showAccountExist(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/iwish/fxml/AccountExistsDialog.fxml"));
            StackPane root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            dialogStage.setScene(scene);

            dialogStage.setWidth(stage.getWidth());
            dialogStage.setHeight(stage.getHeight());
            dialogStage.setX(stage.getX());
            dialogStage.setY(stage.getY());

            dialogStage.showAndWait();
        } catch (IOException ex) {
            System.getLogger(Dialog.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
