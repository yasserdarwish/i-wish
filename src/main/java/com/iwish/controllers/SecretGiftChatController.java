/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.models.ChatMessage;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import com.iwish.service.ChatService;
import com.iwish.model.Response;
import com.iwish.util.Session;
import com.iwish.model.User;
import java.util.List;
import javafx.concurrent.Task;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class SecretGiftChatController implements Initializable {

    private String username = Session.getUsername();
    //private String username = "omar"; // Temporary testing
    private String groupId = "gift101"; // Temporary testing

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
    private HBox chatCard;
    @FXML
    private VBox conversationList;
    @FXML
    private HBox convGift;
    @FXML
    private HBox convOmar;
    @FXML
    private HBox convNour;
    @FXML
    private Label chatTitle;
    @FXML
    private ProgressBar giftProgress;
    @FXML
    private Label giftPercent;
    @FXML
    private VBox messageStream;
    @FXML
    private VBox bubbleOmar;
    @FXML
    private VBox bubbleYou;
    @FXML
    private VBox bubbleNour;
    @FXML
    private TextField messageField;
    @FXML
    private Button sendButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        messageStream.getChildren().clear();

        ChatService.setOnMessage(this::displayMessage);

        sendButton.setOnAction(event -> send(event));

        conversationList.getChildren().removeAll(convOmar, convNour);

        if (username != null && !username.isBlank()) {
            loadFriends();
        }
    }

    private void addMessageBubble(String sender, String text) {

        boolean isMine = username.equals(sender);

        HBox row = new HBox();
        row.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        VBox bubble = new VBox(4);
        bubble.getStyleClass().add(isMine ? "bubble-out" : "bubble-in");

        Label senderLabel = new Label(isMine ? "You" : sender);
        senderLabel.getStyleClass().add(
                isMine ? "bubble-name-out" : "bubble-name");

        Label messageLabel = new Label(text);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);
        messageLabel.getStyleClass().add(
                isMine ? "bubble-text-out" : "bubble-text");

        bubble.getChildren().addAll(senderLabel, messageLabel);
        row.getChildren().add(bubble);
        messageStream.getChildren().add(row);
    }

    private void displayMessage(ChatMessage incoming) {

        Platform.runLater(() -> {

            if (incoming.getType().equals("GROUP")
                    && incoming.getConversationId().equals(groupId)) {

                addMessageBubble(
                        incoming.getSender(),
                        incoming.getMessage());
            }
        });
    }

    @FXML
    private void send(ActionEvent event) {

        String message = messageField.getText();

        if (message.isBlank()) {
            return;
        }

        try {

            Response response = ChatService.sendMessage(
                    "GROUP", groupId, message
            );

            if (response.isSuccess()) {

                addMessageBubble(username, message);
                messageField.clear();

            } else {
                System.out.println(response.getMessage());
            }

        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void loadFriends() {

        Task<List<User>> task = new Task<>() {

            @Override
            protected List<User> call() throws Exception {
                return ChatService.getChatFriends(username);
            }
        };

        task.setOnSucceeded(event -> {

            for (User friend : task.getValue()) {

                HBox row = DirectChatController.createFriendRow(
                        friend.getUserName(),
                        () -> {
                            try {
                                DirectChatController.openConversation(
                                        friend.getUserName());
                            } catch (IOException ex) {
                                ex.printStackTrace();
                            }
                        }
                );

                conversationList.getChildren().add(row);
            }
        });

        task.setOnFailed(event
                -> task.getException().printStackTrace());

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}
