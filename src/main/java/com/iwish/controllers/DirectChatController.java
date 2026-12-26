/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.controllers;

import com.iwish.models.ChatMessage;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.io.IOException;
import javafx.application.Platform;
import javafx.geometry.Pos;
import com.iwish.service.ChatService;
import com.iwish.model.Response;
import com.iwish.util.Session;
import com.iwish.model.User;
import java.util.List;
import javafx.concurrent.Task;
import javafx.scene.layout.Region;
import com.iwish.App;
import java.util.TreeSet;
import com.iwish.models.GiftChat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * FXML Controller class
 *
 * @author Yasser
 */

   
public class DirectChatController implements Initializable {

    private String selectedReceiver;//who i am sending to 
    private static String requestedReceiver;
    private String username = Session.getUsername();
    private final TreeSet<Integer> displayedMessageIds = new TreeSet<>();
    

    static HBox createGiftRow(GiftChat group, Runnable action) {

        HBox row = new HBox();
        row.getStyleClass().add("conv-item");

        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().add("conv-icon");

        Region icon = new Region();

        icon.getStyleClass().addAll(
                "icon", "icon-gift", "icon-sm", "icon-brand"
        );

        iconBox.getChildren().add(icon);

        Label name = new Label("Gift Chat: " + group.getGiftName());
        name.getStyleClass().add("conv-title");

        Label subtitle = new Label("For " + group.getRecipient());
        subtitle.getStyleClass().add("conv-sub");

        VBox details = new VBox(1, name, subtitle);

        row.getChildren().addAll(iconBox, details);

        row.setOnMouseClicked(event -> action.run());

        return row;
    }

    private void loadGiftChats() {

        Task<List<GiftChat>> task = new Task<>() {

            @Override
            protected List<GiftChat> call() throws Exception {
                return ChatService.getGiftChats();
            }
        };

        task.setOnSucceeded(event -> {

            for (GiftChat group : task.getValue()) {

                HBox row = createGiftRow(group, () -> {

                    try {
                        SecretGiftChatController.openGroup(
                                group.getGroupId());
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                });

                conversationList.getChildren().add(row);
            }
        });

        task.setOnFailed(event -> {
            chatStatus.setText("Could not load gift groups");
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
    @FXML
    private Label topbarTitle;
    @FXML
    private StackPane bellButton;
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
    private Label chatStatus;
    @FXML
    private VBox messageStream;
    @FXML
    private VBox bubbleOmar;
    @FXML
    private TextField messageField;
    @FXML
    private Button sendButton;
    @FXML
    private Label senderInitials;
    @FXML
    private Label giftName;
    @FXML
    private Label receiverName;
    @FXML
    private Label Receiver2Name;
    @FXML
    private Label receiverNameTitle;
    @FXML
    private Label receiverNameChat;
    @FXML
    private Label message;

    /**
     * Initializes the controller class.
     */
    private void addMessageBubble(
            int messageId, String sender, String text, Long sentAt) {

        if (!displayedMessageIds.add(messageId)) {
            return;
        }

        boolean isMine = username.equals(sender);

        HBox row = new HBox();

        row.setAlignment(
                isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT
        );

        Label messageLabel = new Label(text);

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(400);

        messageLabel.getStyleClass().add(
                isMine ? "bubble-text-out" : "bubble-text"
        );

        VBox bubble = new VBox(messageLabel);

        bubble.getStyleClass().add(
                isMine ? "bubble-out" : "bubble-in"
        );

        Label timestampLabel = createTimestampLabel(sentAt);

        VBox messageBox = new VBox(3, bubble, timestampLabel);

        messageBox.setAlignment(
                isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT
        );

        messageBox.setFillWidth(false);

        row.getChildren().add(messageBox);

        int position = displayedMessageIds.headSet(messageId).size();

        messageStream.getChildren().add(position, row);
    }

    private void loadPrivateHistory(String friendUsername) {

        Task<List<ChatMessage>> task = new Task<>() {

            @Override
            protected List<ChatMessage> call() throws Exception {
                return ChatService.getPrivateMessages(friendUsername);
            }
        };

        task.setOnSucceeded(event -> {

            if (!friendUsername.equals(selectedReceiver)) {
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

     void selectFriend(String friendUsername, String friendName) {

        if (friendUsername.equals(username)) {
            return;
        }

        if (friendUsername.equals(selectedReceiver)) {
            return;
        }

        selectedReceiver = friendUsername;
        sendButton.setDisable(false);
        messageStream.getChildren().clear();
        displayedMessageIds.clear();

        receiverNameTitle.setText(friendName);

        loadPrivateHistory(friendUsername);
    }

    private void displayMessage(ChatMessage incoming) {

        Platform.runLater(() -> {

            if (incoming.getType().equals("DIRECT")
                    && incoming.getConversationId().equals(selectedReceiver)) {

                addMessageBubble(
                        incoming.getMessageId(),
                        incoming.getSender(),
                        incoming.getMessage(),
                        incoming.getSentAt()
                );
            }
        });
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
sendButton.setDisable(true);
        messageStream.getChildren().clear();
        senderInitials.setText(Session.getInitials());
        ChatService.setOnMessage(this::displayMessage);

        conversationList.getChildren().removeAll(
                convGift, convOmar, convNour
        );

        receiverNameTitle.setText("Select a conversation");

        if (username != null && !username.isBlank()) {

            loadFriends(requestedReceiver);
            loadGiftChats();
        }
    }

    @FXML
    private void send(ActionEvent event) {

        String message = messageField.getText();

        if (selectedReceiver == null || message.isBlank()) {
            return;
        }

        try {

            Response response = ChatService.sendMessage(
                    "DIRECT", selectedReceiver, message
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

    static HBox createFriendRow(String friendUsername, Runnable action) {
        HBox row = new HBox();
        row.getStyleClass().add("conv-item");

        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().add("conv-icon");

        Region icon = new Region();
        icon.getStyleClass().addAll(
                "icon", "icon-chat", "icon-sm", "icon-brand"
        );

        iconBox.getChildren().add(icon);

        Label name = new Label(friendUsername);
        name.getStyleClass().add("conv-title");

        Label subtitle = new Label("Direct message");
        subtitle.getStyleClass().add("conv-sub");

        VBox details = new VBox(1, name, subtitle);

        row.getChildren().addAll(iconBox, details);

        row.setOnMouseClicked(event -> action.run());

        return row;
    }

    private void addFriendConversation(User friend) {

        String name = friend.getUserName();

        HBox row = createFriendRow(name,
                () -> selectFriend(name, name));

        conversationList.getChildren().add(row);
    }

    private void loadFriends(String receiverToOpen) {

        Task<List<User>> task = new Task<>() {

            @Override
            protected List<User> call() throws Exception {
                return ChatService.getChatFriends(username);
            }
        };

        task.setOnSucceeded(event -> {

            for (User friend : task.getValue()) {

                addFriendConversation(friend);

                if (friend.getUserName().equals(receiverToOpen)) {
                    selectFriend(
                            friend.getUserName(),
                            friend.getUserName()
                    );
                }
            }
        });

        task.setOnFailed(event -> {
            chatStatus.setText("Could not load friends");
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public static void openConversation(String friendUsername)
            throws IOException {

        requestedReceiver = friendUsername;

        try {
            App.setRoot("fxml/DirectChat");
        } finally {
            requestedReceiver = null;
        }
    }

    static Label createTimestampLabel(Long sentAt) {

        String time = "Time unavailable";

        if (sentAt != null) {

            DateTimeFormatter formatter = DateTimeFormatter
                    .ofPattern("dd MMM yyyy, hh:mm a")
                    .withZone(ZoneId.systemDefault());

            time = formatter.format(Instant.ofEpochMilli(sentAt));
        }

        Label timestampLabel = new Label(time);

        timestampLabel.getStyleClass().add("message-timestamp");

        return timestampLabel;
    }
}
