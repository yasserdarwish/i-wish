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
import com.iwish.App;
import com.iwish.models.GiftChat;
import java.util.TreeSet;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class SecretGiftChatController implements Initializable {

    private String username = Session.getUsername();
    private String groupId;

    private final TreeSet<Integer> displayedMessageIds
            = new TreeSet<>();
    private static String requestedGroupId;

    public static void openGroup(String groupId)
            throws IOException {

        requestedGroupId = groupId;

        try {
            App.setRoot("fxml/SecretGiftChat");
        } finally {
            requestedGroupId = null;
        }
    }
    @FXML
    private Label hiddenRecipient;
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
sendButton.setDisable(true);
        messageStream.getChildren().clear();
        topAvatar.setText(Session.getInitials());

        ChatService.setOnMessage(this::displayMessage);

        sendButton.setOnAction(event -> send(event));

        conversationList.getChildren().removeAll(
                convGift, convOmar, convNour
        );

        chatTitle.setText("Select a gift conversation");
        hiddenRecipient.setText("");
        giftProgress.setProgress(0);
        giftPercent.setText("");

        sendButton.setDisable(true);

        if (username != null && !username.isBlank()) {
            loadFriends();
            loadGiftChats(requestedGroupId);
        }
    }

    private void loadGiftChats(String groupToOpen) {

        Task<List<GiftChat>> task = new Task<>() {

            @Override
            protected List<GiftChat> call() throws Exception {
                return ChatService.getGiftChats();
            }
        };

        task.setOnSucceeded(event -> {

            for (GiftChat group : task.getValue()) {

                HBox row = DirectChatController.createGiftRow(
                        group, () -> selectGroup(group));

                conversationList.getChildren().add(row);

                if (group.getGroupId().equals(groupToOpen)) {
                    selectGroup(group);
                }
            }

            if (groupId == null && groupToOpen != null) {
                chatTitle.setText("Group unavailable");
            }
        });

        task.setOnFailed(event
                -> task.getException().printStackTrace());

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void selectGroup(GiftChat group) {
sendButton.setDisable(false);
        if (group.getGroupId().equals(groupId)) {
            return;
        }

        groupId = group.getGroupId();

        messageStream.getChildren().clear();
        displayedMessageIds.clear();

        chatTitle.setText("Gift Chat: " + group.getGiftName());

        hiddenRecipient.setText(
                "Hidden from " + group.getRecipient());

        double progress = group.getPrice() > 0
                ? group.getCollectedAmount() / group.getPrice()
                : 0;

        progress = Math.max(0, Math.min(1, progress));

        giftProgress.setProgress(progress);

        giftPercent.setText(
                Math.round(progress * 100) + "%");

        sendButton.setDisable(false);

        loadGroupHistory(groupId);
    }

    private void loadGroupHistory(String selectedGroupId) {

        Task<List<ChatMessage>> task = new Task<>() {

            @Override
            protected List<ChatMessage> call() throws Exception {
                return ChatService.getGroupMessages(selectedGroupId);
            }
        };

        task.setOnSucceeded(event -> {

            if (!selectedGroupId.equals(groupId)) {
                return;
            }

            for (ChatMessage message : task.getValue()) {

                addMessageBubble(
                        message.getMessageId(),
                        message.getSender(),
                        message.getMessage(),
                        message.getSentAt()
                );
            }
        });

        task.setOnFailed(event
                -> task.getException().printStackTrace());

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void addMessageBubble(
            int messageId, String sender, String text, Long sentAt) {

        if (!displayedMessageIds.add(messageId)) {
            return;
        }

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

        Label timestampLabel
                = DirectChatController.createTimestampLabel(sentAt);

        VBox messageBox = new VBox(3, bubble, timestampLabel);

        messageBox.setAlignment(
                isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT
        );

        messageBox.setFillWidth(false);

        row.getChildren().add(messageBox);

        int position = displayedMessageIds.headSet(messageId).size();

        messageStream.getChildren().add(position, row);
    }

    private void displayMessage(ChatMessage incoming) {

        Platform.runLater(() -> {

            if (groupId != null
                    && incoming.getType().equals("GROUP")
                    && groupId.equals(incoming.getConversationId())) {

                addMessageBubble(
                        incoming.getMessageId(),
                        incoming.getSender(),
                        incoming.getMessage(),
                        incoming.getSentAt()
                );
            }
        });
    }

    @FXML
    private void send(ActionEvent event) {

        String message = messageField.getText();

        if (groupId == null || message.isBlank()) {
            return;
        }

        try {

            Response response = ChatService.sendMessage(
                    "GROUP", groupId, message
            );

            if (response.isSuccess()) {

                addMessageBubble(
                        response.getData().get("messageId").getAsInt(),
                        username,
                        message,
                        ChatService.readSentAt(response.getData())
                );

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
