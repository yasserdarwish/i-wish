/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.App;
import com.iwish.helper.InputValidation;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import com.iwish.helper.Dialog;
import com.iwish.model.Request;
import com.iwish.network.RequestType;
import com.iwish.model.User;
import com.iwish.util.JsonUtil;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import com.iwish.model.Response;
import com.iwish.service.AuthService;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.stage.Window;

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

    private final AuthService authService = new AuthService();

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        InputValidation.setupClearOnType(nameField, nameErrorLabel);
        InputValidation.setupClearOnType(emailField, emailErrorLabel);
        InputValidation.setupClearOnType(passwordField, passwordErrorLabel);
        InputValidation.setupClearOnType(confirmPasswordField, confirmPasswordErrorLabel);
    }

    @FXML
    private void btnRegister(ActionEvent event) throws IOException {
        String username = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();
        boolean isValid = true;

        if (email.isEmpty() || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$") || email.length() > 100) {
            InputValidation.setFieldError(emailField, emailErrorLabel, "Enter a valid email address.");
            isValid = false;
        }

        if (username.isEmpty() || username.length() < 3 || username.length() > 50) {
            InputValidation.setFieldError(nameField, nameErrorLabel, "Enter a valid user name.");
            isValid = false;
        }

        if (password.isEmpty() || password.length() < 6 || password.length() > 255) {
            InputValidation.setFieldError(passwordField, passwordErrorLabel, "Password must be at least 6 characters");
            isValid = false;
        }

        if (confirmPassword.isEmpty() || !password.equals(confirmPassword)) {
            InputValidation.setFieldError(confirmPasswordField, confirmPasswordErrorLabel, "Confirm password must be identical to password");
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        // Prevent multiple clicks while registering
        registerButton.setDisable(true);

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() throws Exception {
                return authService.register(username, email, password);
            }
        };

        task.setOnSucceeded(e -> {
            registerButton.setDisable(false);

            Response response = task.getValue();

            Window owner = registerButton.getScene().getWindow();

            if (response.isSuccess()) {
                AlertDialogController.showSuccess(owner, "Registration", response.getMessage());

                nameField.clear();
                emailField.clear();
                passwordField.clear();
                confirmPasswordField.clear();
                
                try {
                    App.setRoot("fxml/SignIn");
                } catch (IOException ex) {
                    System.getLogger(RegisterController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                }
            } else {
                AlertDialogController.showError(owner, "Registration failed", response.getMessage());

            }
        });

        task.setOnFailed(e -> {
            registerButton.setDisable(false);

            AlertDialogController.showError(
                    registerButton.getScene().getWindow(),
                    "Connection error",
                    "Could not communicate with the server. Please try again.");
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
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
