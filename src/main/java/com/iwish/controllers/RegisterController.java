/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.App;
import com.iwish.DAO.UserDAO;
import com.iwish.helper.RegisterValidation;
import java.io.IOException;
import java.net.URL;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import com.iwish.helper.Dialog;
import java.sql.SQLException;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class RegisterController implements Initializable {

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
    private TextField nameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Button registerButton;
    @FXML
    private Label signInLink;
    @FXML
    private Label nameErrorLabel;
    @FXML
    private Label emailErrorLabel;
    @FXML
    private Label passwordErrorLabel;
    @FXML
    private Label confirmPasswordErrorLabel;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        RegisterValidation.setupClearOnType(nameField, nameErrorLabel);
        RegisterValidation.setupClearOnType(emailField, emailErrorLabel);
        RegisterValidation.setupClearOnType(passwordField, passwordErrorLabel);
        RegisterValidation.setupClearOnType(confirmPasswordField, confirmPasswordErrorLabel);
    }

    @FXML
    private void btnRegister(ActionEvent event) throws IOException {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();
        boolean isValid = true;
        
        if (email.isEmpty() || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            RegisterValidation.setFieldError(emailField, emailErrorLabel, "Enter a valid email address.");
            isValid = false;
        }
        
        if (name.isEmpty() || name.length() < 3) {
            RegisterValidation.setFieldError(nameField, nameErrorLabel, "Enter a valid user name.");
            isValid = false;
        }
        
        if (password.isEmpty() || password.length() < 6) {
            RegisterValidation.setFieldError(passwordField, passwordErrorLabel, "Password must be at least 6 characters");
            isValid = false;
        }
        
        if (confirmPassword.isEmpty() || !password.equals(confirmPassword)) {
            RegisterValidation.setFieldError(confirmPasswordField, confirmPasswordErrorLabel, "Confirm password must be identical to password");
            isValid = false;
        }
        
        if (!isValid) return;
        
        try {
            UserDAO.register(name, email, password);
            App.setRoot("fxml/MyWishList");
        } catch (SQLException ex) {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            new Dialog().showAccountExist(stage);
        }
    }

    @FXML
    private void signinClicked(MouseEvent event) {
        try {
            App.setRoot("fxml/SignIn");
        } catch (IOException ex) {
            System.getLogger(RegisterController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
