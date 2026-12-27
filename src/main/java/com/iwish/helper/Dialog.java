/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.helper;

import com.iwish.controllers.ContributeDialogController;
import com.iwish.controllers.ContributionSuccessDialogController;
import com.iwish.controllers.SignOutDialogController;
import com.iwish.model.Wish;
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

//    public void showAccountExist(Stage stage) {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/iwish/fxml/AccountExistsDialog.fxml"));
//            StackPane root = loader.load();
//
//            Stage dialogStage = new Stage();
//            dialogStage.initModality(Modality.APPLICATION_MODAL);
//            dialogStage.initStyle(StageStyle.TRANSPARENT);
//
//            Scene scene = new Scene(root);
//            scene.setFill(Color.TRANSPARENT);
//            dialogStage.setScene(scene);
//
//            dialogStage.setWidth(stage.getWidth());
//            dialogStage.setHeight(stage.getHeight());
//            dialogStage.setX(stage.getX());
//            dialogStage.setY(stage.getY());
//
//            dialogStage.showAndWait();
//        } catch (IOException ex) {
//            System.getLogger(Dialog.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
//        }
//    }
    
    public static boolean showSignOut(Stage owner) {
        try {
            FXMLLoader loader = new FXMLLoader(Dialog.class.getResource("/com/iwish/fxml/SignOutDialog.fxml"));
            StackPane root = loader.load();

            SignOutDialogController controller = loader.getController();

            Stage dialogStage = new Stage();
            dialogStage.initOwner(owner);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            dialogStage.setScene(scene);

            dialogStage.setWidth(owner.getWidth());
            dialogStage.setHeight(owner.getHeight());
            dialogStage.setX(owner.getX());
            dialogStage.setY(owner.getY());

            dialogStage.showAndWait();

            return controller.isConfirmed();

        } catch (IOException ex) {
            System.getLogger(Dialog.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }
    }

    public void showAccountExist(Stage stage) {
        showOverlay(stage, "/com/iwish/fxml/AccountExistsDialog.fxml", null);
    }

    /**
     * Opens the contribute dialog over the given window.
     */
    public void showContribute(Stage owner, Wish wish, Runnable onContributed) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/iwish/fxml/ContributeDialog.fxml"));
            StackPane root = loader.load();

            ContributeDialogController controller = loader.getController();
            controller.init(owner, wish, onContributed);

            Stage dialogStage = buildStage(owner, root);
            dialogStage.show();

        } catch (IOException ex) {
            System.getLogger(Dialog.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    /**
     * Small confirmation after a contribution goes through.
     */
    public static void showContributionSuccess(Stage owner, String message) {
        try {
            FXMLLoader loader = new FXMLLoader(Dialog.class.getResource("/com/iwish/fxml/ContributionSuccessDialog.fxml"));
            StackPane root = loader.load();

            ContributionSuccessDialogController controller = loader.getController();
            controller.setMessage(message);

            Stage dialogStage = buildStage(owner, root);
            dialogStage.show();

        } catch (IOException ex) {
            System.getLogger(Dialog.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private void showOverlay(Stage owner, String fxml, Object unused) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            StackPane root = loader.load();
            buildStage(owner, root).show();
        } catch (IOException ex) {
            System.getLogger(Dialog.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private static Stage buildStage(Stage owner, StackPane root) {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initStyle(StageStyle.TRANSPARENT);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        dialogStage.setScene(scene);

        if (owner != null) {
            dialogStage.setWidth(owner.getWidth());
            dialogStage.setHeight(owner.getHeight());
            dialogStage.setX(owner.getX());
            dialogStage.setY(owner.getY());
        }
        return dialogStage;
    }
}
