package com.iwish.controllers;

import com.iwish.App;
import com.iwish.service.ContributionService;
import com.iwish.util.Session;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.AudioClip;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * The page the receiver lands on from "Open surprise": the congratulations, the
 * clip, and everyone who chipped in.
 *
 * @author Yasser
 */
public class SurpriseController implements Initializable {

    @FXML
    private HBox pageRoot;
    @FXML
    private StackPane videoHolder;
    @FXML
    private MediaView mediaView;
    @FXML
    private Label subtitleLabel;
    @FXML
    private Label videoCaption;
    @FXML
    private Label topAvatar;
    @FXML
    private Button backButton;
    @FXML
    private VBox contributorList;

    /**
     * Filled by the caller before navigating, then read in initialize.
     */
    private static int pendingWishId = -1;
    private static String pendingItemName = "your gift";
    private boolean retried;
    private int attempts;

    private MediaPlayer player;
    private AudioClip sound;

    /**
     * Call this from the Open surprise button.
     */
    public static void prepare(int wishId, String itemName) {
        pendingWishId = wishId;
        pendingItemName = (itemName == null || itemName.isBlank())
                ? "your gift"
                : itemName;
    }

    /**
     * Prepare and navigate in one line.
     */
    public static void open(int wishId, String itemName) throws IOException {
        prepare(wishId, itemName);
        App.setRoot("fxml/Surprise");
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        topAvatar.setText(Session.getInitials());

        backButton.setOnAction(e -> goBack());

        clipVideoFrame();

        mediaView.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                PauseTransition wait = new PauseTransition(Duration.millis(150));
                wait.setOnFinished(e -> startVideo());
                wait.play();
            }
        });

        pageRoot.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene == null) {
                    disposeVideo();
                }
            });

            if (pendingWishId <= 0) {
                subtitleLabel.setText("Your friends came together and bought you "
                        + pendingItemName + ".");
                return;
            }

            loadContributions();
        }

    private void goBack() {
        disposeVideo();
        try {
            App.setRoot("fxml/MyWishList");
        } catch (IOException ex) {
            System.getLogger(SurpriseController.class.getName())
                    .log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    private void startVideo() {

        if (player != null) {
            return;
        }

        URL url = getClass().getResource("/com/iwish/videos/gift.mp4");

        if (url == null) {
            videoCaption.setText("A surprise video from your friends");
            return;
        }

        try {
            URL audioUrl = getClass().getResource("/com/iwish/videos/gift-audio.mp3");
            if (audioUrl != null) {
                sound = new AudioClip(audioUrl.toExternalForm());
            }

            Media media = new Media(url.toExternalForm());
            player = new MediaPlayer(media);

            // Once, no controls, no looping. A MediaView on its own has no
            // transport bar, which is exactly what we want here.
            player.setCycleCount(1);
            player.setAutoPlay(true);

            mediaView.setMediaPlayer(player);

            player.setOnPlaying(() -> {
//                poster.setVisible(false);
                if (sound != null && !sound.isPlaying()) {
                    sound.play();
                }
            });

            mediaView.setPreserveRatio(true);
            mediaView.setFitHeight(360);

            player.setOnError(() -> {
                System.err.println("clip error " + player.getError());
                if (attempts++ < 2) {
                    disposeVideo();
                    PauseTransition wait = new PauseTransition(Duration.millis(400));
                    wait.setOnFinished(e -> startVideo());
                    wait.play();
                }
            });
        } catch (MediaException ex) {
            System.err.println("Surprise clip could not load: " + ex.getMessage());
        }
    }

    private void disposeVideo() {

        if (sound != null) {
            sound.stop();
        }

        if (player != null) {
            player.stop();
            player.dispose();
            player = null;
        }
    }

    private void clipVideoFrame() {
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(videoHolder.widthProperty());
        clip.heightProperty().bind(videoHolder.heightProperty());
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        videoHolder.setClip(clip);
    }

    private void loadContributions() {

        Task<List<String[]>> task = new Task<>() {
            @Override
            protected List<String[]> call() throws Exception {
                return ContributionService.getContributions(pendingWishId);
            }
        };

        task.setOnSucceeded(e -> {
            List<String[]> rows = task.getValue();
            subtitleLabel.setText(subtitleFor(rows));
            showContributors(rows);
        });

        task.setOnFailed(e -> {
            subtitleLabel.setText("Your friends came together and bought you "
                    + pendingItemName + ".");
            showContributors(new ArrayList<>());
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task, "surprise-load");
        thread.setDaemon(true);
        thread.start();
    }

    private String subtitleFor(List<String[]> rows) {

        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String[] row : rows) {
            unique.add(row[0]);
        }

        if (unique.isEmpty()) {
            return "Your friends came together and bought you " + pendingItemName + ".";
        }

        return joinNames(new ArrayList<>(unique)) + " bought you " + pendingItemName + ".";
    }

    private String joinNames(List<String> names) {
        if (names.size() == 1) {
            return names.get(0);
        }
        if (names.size() == 2) {
            return names.get(0) + " and " + names.get(1);
        }
        String last = names.remove(names.size() - 1);
        return String.join(", ", names) + " and " + last;
    }

    private void showContributors(List<String[]> rows) {

        contributorList.getChildren().clear();

        if (rows.isEmpty()) {
            Label empty = new Label("No contributions recorded for this wish.");
            empty.getStyleClass().add("subtitle");
            contributorList.getChildren().add(empty);
            return;
        }

        // Someone can chip in more than once, so add it up per person.
        Map<String, Double> totals = new LinkedHashMap<>();
        for (String[] row : rows) {
            double amount;
            try {
                amount = Double.parseDouble(row[1]);
            } catch (NumberFormatException ex) {
                amount = 0;
            }
            totals.merge(row[0], amount, Double::sum);
        }

        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            contributorList.getChildren().add(
                    contributorRow(entry.getKey(), entry.getValue()));
        }
    }

    private Node contributorRow(String username, double amount) {

        HBox row = new HBox();
        row.getStyleClass().add("contributor-row");

        Label avatar = new Label(initials(username));
        avatar.getStyleClass().addAll("avatar", "avatar-lav");

        Label name = new Label(username);
        name.getStyleClass().add("list-row-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label money = new Label(money(amount));
        money.getStyleClass().add("strong");

        row.getChildren().addAll(avatar, name, spacer, money);
        return row;
    }

    private String initials(String username) {
        if (username == null || username.isBlank()) {
            return "?";
        }
        String[] parts = username.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private String money(double amount) {
        return String.format("$%.2f", amount);
    }
}
