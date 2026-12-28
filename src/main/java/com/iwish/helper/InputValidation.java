/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.helper;

import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;

/**
 *
 * @author Yasser
 */
public class InputValidation {
    
    public static void setFieldError(TextInputControl field, Label errorLabel, String message) {
        if (message != null && !message.isEmpty()) {
            if (!field.getStyleClass().contains("error-field")) {
                field.getStyleClass().add("error-field");
            }
            errorLabel.setText(message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        } else {
            field.getStyleClass().remove("error-field");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }
    
    public static void setupClearOnType(TextInputControl field, Label errorLabel) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            setFieldError(field, errorLabel, null);
        });
    }
    
    public static void showError(Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
