/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;
import com.iwish.App;
import com.iwish.Database.Database;
import com.iwish.model.Session;

import com.iwish.model.User;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class SignInController implements Initializable {


    @FXML
    private Label authHeadline1;
    @FXML
    private Label authHeadline2;
    @FXML
    private Label authHeadline3;
    @FXML
    private Region authArt;
    @FXML
    private VBox authForm;
    @FXML
    private Label authTitle;
    @FXML
    private Label authSubtitle;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button signInButton;
    @FXML
    private Label createAccountLink;
    @FXML
    private Label previewNote;
    @FXML
    private Label openDemoLink;
    @FXML
    private Label serverPreviewLink;
    @FXML
    private Label errorLabel;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void handleSignIn(ActionEvent event) {
        
        String email= emailField.getText() == null? "": emailField.getText().trim();
    
        String password = passwordField.getText()== null? "": passwordField.getText();
    if(!validateInput(email, password)){
        return;
    }
    try{
        Database db = new Database();
        User authenticatedUser =db.authenticateUser(email, password);
        if(authenticatedUser== null){
        showError("Invalid email or password");
        return;
        }
    
        
       Session.setCurrentUser(authenticatedUser); 
       
       
       
       
    goToNextScreen(authenticatedUser, event);
    } catch(SQLException e){
    e.printStackTrace();
    showError("database connection error.try again later");
    }
    }
    private boolean validateInput(String email, String password){
    if(email.isEmpty() || password.isEmpty()){
    showError("please enter both email and password");
    return false;
    }
    return true;
   }
    
   // User userAuthentication = database.authenticateUser(email, password);
    
    private void showError(String message){
       errorLabel.setText(message);
       errorLabel.setVisible(true);
       errorLabel.setManaged(true);
    }

    @FXML
    private void handleCreateAccount(MouseEvent event) {
        try {
            Parent root =FXMLLoader.load(getClass().getResource("/com/iwish/fxml/Register.fxml"));
             Scene scene = createAccountLink.getScene();
               scene.setRoot(root);            
        } catch (IOException ex) {
            System.getLogger(SignInController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }   
    }
    
    private void goToNextScreen(User authentication, ActionEvent event){
        try {
             /* try {
            Parent root =FXMLLoader.load(getClass().getResource("/com/iwish/fxml/MyWishList.fxml"));
            Scene scene = signInButton.getScene();
            scene.setRoot(root);
            
            } catch (IOException ex) {
            System.getLogger(SignInController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }*/
            App.setRoot("fxml/MyWishList");
        } catch (IOException ex) {
            System.getLogger(SignInController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }
    
}
