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
import com.iwish.network.ChatClient;
import javafx.application.Platform;
import javafx.geometry.Pos;

/**
 * FXML Controller class
 *
 * @author Yasser
 */
public class DirectChatController implements Initializable {

    private ChatClient chatClient;
   
    private String selectedReceiver;//who i am sending to 
   
private String username = "omar"; // Temporary testing
private String groupId = "gift101"; // Temporary testing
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
    private void selectFriend(String friendUsername, String friendName) {

        if (friendUsername.equals(username)) {
            return;
        }

        selectedReceiver = friendUsername;

        receiverNameTitle.setText(friendName);
    }

    private void addMessageBubble(String sender, String text) {

        HBox row = new HBox();

        if (sender.equals(username)) {
            row.setAlignment(Pos.CENTER_RIGHT);
        } else {
            row.setAlignment(Pos.CENTER_LEFT);
        }

        Label messageLabel = new Label(text);

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(400);
        messageLabel.getStyleClass().add("bubble-text");

        VBox bubble = new VBox(messageLabel);
        bubble.getStyleClass().add("bubble-in");

        row.getChildren().add(bubble);

        messageStream.getChildren().add(row);
    }

    private void displayMessage(ChatMessage incoming) {

        Platform.runLater(() -> {

            if (incoming.getType().equals("DIRECT")
                    && incoming.getConversationId().equals(selectedReceiver)) {

                addMessageBubble(
                        incoming.getSender(),
                        incoming.getMessage());
            }
        });
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        /* chatClient = new ChatClient(username);
          chatClient.start();
          //Whenever the user presses this button, execute my send function.
          convOmar.setOnMouseClicked(event ->
        selectFriend("omar", "Omar Hassan"));

convNour.setOnMouseClicked(event ->
        selectFriend("nour", "Nour Ali"));*/
        // Remove the example message from FXML
        messageStream.getChildren().clear();

        chatClient = new ChatClient(username,
                incoming -> displayMessage(incoming));

        chatClient.start();

        convOmar.setOnMouseClicked(event
                -> selectFriend("omar", "Omar Hassan"));

        convNour.setOnMouseClicked(event
                -> selectFriend("nour", "Nour Ali"));
    }

    @FXML
    private void send(ActionEvent event) {

        String message = messageField.getText();

        if (selectedReceiver == null || message.isBlank()) {
            return;
        }

        try {
            chatClient.sendMessage("DIRECT", selectedReceiver, message);
            addMessageBubble(username, message);
            messageField.clear();

        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

}
