/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.google.gson.reflect.TypeToken;
import com.iwish.model.Item;
import com.iwish.model.Notification;
import com.iwish.model.Response;
import com.iwish.network.NetworkManager;
import com.iwish.service.NotificationService;
import com.iwish.util.JsonUtil;
import com.iwish.util.Session;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class NotificationsController implements Initializable {

    @FXML
    private Label topbarTitle;
    @FXML
    private StackPane bellButton;
    @FXML
    private Label topAvatar;
    @FXML
    private ScrollPane contentScroll;
    @FXML
    private Label pageTitle;
    @FXML
    private Label pageSubtitle;
    @FXML
    private Label filterChip0;
    @FXML
    private Label filterChip1;
    @FXML
    private Label filterChip2;
    @FXML
    private VBox notificationList;

    private final NotificationService notificationService = new NotificationService();
    private final ArrayList<Notification> notifications = new ArrayList<>();

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        topAvatar.setText(Session.getInitials());

        loadNotifications();
        NetworkManager.getInstance().setOnEvent(response -> {
            String event = response.getData().get("event").getAsString();

            Platform.runLater(() -> {
                switch (event) {
                    case "NOTIFICATIONS_CHANGED":
                        loadNotifications();
                        break;
                }
            });
        });
    }

    private void loadNotifications() {

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() throws Exception {
                return notificationService.getNotifications(Session.getCurrentUser());
            }
        };

        task.setOnSucceeded(event -> {
            Response response = task.getValue();

            if (response == null || !response.isSuccess() || response.getData() == null) {
                showEmpty();
                return;
            }

            Type listType = new TypeToken<List<Notification>>() {
            }.getType();

            List<Notification> loaded = JsonUtil.fromJson(response.getData().getAsJsonObject().get("notifications"), listType);

            notifications.clear();
            if (loaded != null) {
                notifications.addAll(loaded);
            }
            show(notifications);

        });

        task.setOnFailed(event -> {
            showEmpty();
        });

        Thread thread = new Thread(task, "notifications-load");
        thread.setDaemon(true);
        thread.start();
    }

    private void show(List<Notification> items) {
        notificationList.getChildren().clear();

        if (items == null || items.isEmpty()) {
            showEmpty();
            return;
        }

        for (Notification n : items) {
            Node row = buildRow(n);
            if (row != null) {
                notificationList.getChildren().add(row);
            }
        }
    }

    private Node buildRow(Notification n) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/iwish/fxml/NotificationRow.fxml"));
            Node row = loader.load();
            NotificationRowController controller = loader.getController();
            controller.setData(n);
            return row;
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    private void showEmpty() {
        notificationList.getChildren().clear();
        Label empty = new Label("You don't have any notifications");
        empty.getStyleClass().add("subtitle");
        notificationList.getChildren().add(empty);
    }
}
