/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.App;
import com.iwish.util.Session;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class SidebarController implements Initializable {


    @FXML
    private VBox sidebarRoot;
    @FXML
    private HBox userRow;
    @FXML
    private Label sidebarAvatar;
    @FXML
    private Label sidebarUserName;
    @FXML
    private Label sidebarUserRole;
    @FXML
    private HBox signOutItem;
    @FXML
    private Label signOutLabel;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        sidebarUserName.setText(Session.getUsername());
        sidebarAvatar.setText(Session.getInitials());
    }    

    @FXML
    private void btnNotifications(MouseEvent event) {
        try {
            App.setRoot("fxml/Notifications");
        } catch (IOException ex) {
            System.getLogger(SidebarController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    @FXML
    private void btnSignout(MouseEvent event) {
        Session.clear();
        try {
            App.setRoot("fxml/SignIn");
        } catch (IOException ex) {
            System.getLogger(SidebarController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
}
