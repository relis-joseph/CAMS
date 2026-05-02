package com.church;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MediaPlayerWindow {

    private final List<File> playlist = new ArrayList<>();
    private int currentIndex = -1;

    private MediaPlayer mediaPlayer;
    private StackPane center;

    private boolean shuffle = false;
    private boolean repeat = false;
    private boolean playAll = false;
    private int failCount = 0;
    private static final int MAX_FAILS = 3;
    private static boolean TEST_MODE = false;

    public static void setTestMode(boolean value) {
        TEST_MODE = value;
    }

    public void open() {

        JFrame frame = new JFrame("Media Player");
        frame.setSize(950, 650);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JFXPanel fxPanel = new JFXPanel();
        frame.add(fxPanel);

        frame.setVisible(true);

        JButton loadBtn = new JButton("Load Files");
        JButton playBtn = new JButton("▶");
        JButton pauseBtn = new JButton("⏸");
        JButton stopBtn = new JButton("⏹");

        JButton nextBtn = new JButton("⏭");
        JButton prevBtn = new JButton("⏮");

        JButton playAllBtn = new JButton("Play All");
        JButton shuffleBtn = new JButton("Shuffle");
        JButton repeatBtn = new JButton("Repeat");

        JPanel controls = new JPanel();
        controls.add(loadBtn);
        controls.add(playBtn);
        controls.add(pauseBtn);
        controls.add(stopBtn);
        controls.add(prevBtn);
        controls.add(nextBtn);
        controls.add(playAllBtn);
        controls.add(shuffleBtn);
        controls.add(repeatBtn);

        frame.add(controls, java.awt.BorderLayout.SOUTH);

        Platform.runLater(() -> {

            BorderPane root = new BorderPane();
            root.setStyle("-fx-background-color: #111;");

            Label info = new Label("No media loaded");
            info.setStyle("-fx-text-fill: white;");

            center = new StackPane(info);
            root.setCenter(center);

            Scene scene = new Scene(root, 950, 650);
            fxPanel.setScene(scene);

            loadBtn.addActionListener(e -> {

                JFileChooser chooser = new JFileChooser();
                chooser.setMultiSelectionEnabled(true);

                if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {

                    File[] files = chooser.getSelectedFiles();

                    playlist.clear();
                    Collections.addAll(playlist, files);

                    currentIndex = 0;
                    playFile(playlist.get(currentIndex));
                }
            });

            playBtn.addActionListener(e -> {
                if (mediaPlayer != null) mediaPlayer.play();
            });

            pauseBtn.addActionListener(e -> {
                if (mediaPlayer != null) mediaPlayer.pause();
            });

            stopBtn.addActionListener(e -> {
                if (mediaPlayer != null) mediaPlayer.stop();
            });

            nextBtn.addActionListener(e -> playNext());

            prevBtn.addActionListener(e -> playPrevious());

            playAllBtn.addActionListener(e -> {
                playAll = true;
                shuffle = false;
                repeat = false;
                if (!playlist.isEmpty()) {
                    currentIndex = 0;
                    playFile(playlist.get(currentIndex));
                }
            });

            shuffleBtn.addActionListener(e -> {
                shuffle = !shuffle;
            });

            repeatBtn.addActionListener(e -> {
                repeat = !repeat;
            });
        });
    }

    private void handleFailure(File file) {

        failCount++;

        showError("Bad file skipped: " + file.getName());

        if (TEST_MODE) {
            System.out.println("TEST MODE: stop auto navigation after failure");
            return;
        }

        if (failCount >= MAX_FAILS) {
            System.out.println("Stopping playlist due to repeated failures");
            return;
        }

        playNext();
    }
    private void playFile(File file) {

        if (TEST_MODE) {
            System.out.println("TEST MODE: playFile skipped -> " + file.getName());
            return;
        }

        String uri = file.toURI().toString();

        try {

            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            }

            Media media = new Media(uri);
            mediaPlayer = new MediaPlayer(media);

            media.setOnError(() -> handleFailure(file));
            mediaPlayer.setOnError(() -> handleFailure(file));

            mediaPlayer.setOnReady(() -> mediaPlayer.play());

            mediaPlayer.setOnEndOfMedia(() -> {
                if (repeat) {
                    playFile(file);
                } else {
                    playNext();
                }
            });

        } catch (Exception ex) {
            handleFailure(file);
        }
    }
    private void showError(String msg) {

        if (!Platform.isFxApplicationThread()) {
            System.out.println("ERROR (TEST MODE): " + msg);
            return;
        }

        try {
            Platform.runLater(() -> {
                if (center == null) return;

                Label error = new Label(msg);
                error.setStyle(
                        "-fx-text-fill: red;" +
                                "-fx-font-size: 14px;" +
                                "-fx-padding: 20;"
                );

                center.getChildren().setAll(error);
            });
        } catch (IllegalStateException ex) {
            System.out.println("ERROR (SAFE FALLBACK): " + msg);
        }
    }

    private void playNext() {

        if (playlist.isEmpty()) return;

        if (playlist.size() == 1) {
            return;
        }

        if (shuffle) {
            currentIndex = (int) (Math.random() * playlist.size());
        } else {
            currentIndex++;
            if (currentIndex >= playlist.size()) {
                currentIndex = 0;
            }
        }

        playFile(playlist.get(currentIndex));
    }

    private void playPrevious() {

        if (playlist.isEmpty()) return;

        if (playlist.size() == 1) {
            return;
        }

        currentIndex--;
        if (currentIndex < 0) {
            currentIndex = playlist.size() - 1;
        }

        playFile(playlist.get(currentIndex));
    }
    public boolean isPlayAll() {
        return playAll;
    }
    public void setPlayAll(boolean playAll) {
        this.playAll = playAll;
    }
}