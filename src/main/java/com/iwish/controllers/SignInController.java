/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.App;
import com.iwish.Database.Database;
import com.iwish.helper.InputValidation;
import com.iwish.model.Response;

import com.iwish.model.User;
import com.iwish.service.AuthService;
import com.iwish.util.JsonUtil;
import com.iwish.util.Session;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button signInButton;
    @FXML
    private Label errorLabel;

    private final AuthService authService = new AuthService();

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        InputValidation.setupClearOnType(emailField, errorLabel);
        InputValidation.setupClearOnType(passwordField, errorLabel);
    }

    @FXML
    private void handleSignIn(ActionEvent event) {

        String email = emailField.getText() == null ? "" : emailField.getText().trim();

        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            InputValidation.showError(errorLabel, "please enter both email and password");
            return;
        }

        signInButton.setDisable(true);

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() throws Exception {
                return authService.signin(email, password);
            }
        };

        task.setOnSucceeded(e -> {
            signInButton.setDisable(false);

            Response response = task.getValue();

            if (response.isSuccess()) {
                Session.setCurrentUser(
                        JsonUtil.fromJson(response.getData().get("data"), User.class)
                );
                try {
                    System.out.println(response.getData());
                    Session.setCurrentUser(JsonUtil.fromJson(response.getData(), User.class));
                    System.out.println("obj=" + Session.getCurrentUser());
                    System.out.println("name=" + Session.getUsername());
                    App.setRoot("fxml/MyWishList");
                } catch (IOException ex) {
                    System.getLogger(SignInController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login");
                alert.setHeaderText(null);
                alert.setContentText(response.getMessage());
                alert.showAndWait();
            }

        });

        task.setOnFailed(e -> {
            signInButton.setDisable(false);

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Warning");
            alert.setHeaderText(null);
            alert.setContentText("Erorr Signing you in");
            alert.showAndWait();

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void handleCreateAccount(MouseEvent event) {
        try {
            App.setRoot("fxml/Register");
        } catch (IOException ex) {
            System.getLogger(SignInController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
