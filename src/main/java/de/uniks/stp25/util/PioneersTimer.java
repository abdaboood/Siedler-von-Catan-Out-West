package de.uniks.stp25.util;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.util.Duration;

import java.util.Objects;

public class PioneersTimer {
    private double progress = 0.0;
    private double duration;
    private Runnable action;
    private ProgressBar progressBar = null;
    private ProgressIndicator progressIndicator = null;
    private Timeline timeline;


    /**
     * The PioneersTimer is a util class implementing a timer.
     * It executes a given action after a specified time.
     * For this it can return a javafx progress bar or indicator to display the time.
     *
     * @param duration the time in seconds after wich the timer runs the action.
     * @param action the action that is executed after the given time.
     */
    public PioneersTimer(double duration, Runnable action) {
        this.duration = duration;
        this.action = action;

        initTimeLine();
    }

    private void initTimeLine() {
        // setup timeline animation
        int timeToUpdate = 100; // in ms
        timeline = new Timeline(
                new KeyFrame(Duration.millis(timeToUpdate), e -> {
                    progress += ((double) timeToUpdate) / 1000 / duration;
                    updateProgressBar();
                    updateProgressIndicator();
                })
        );
        timeline.setCycleCount((int) (duration / timeToUpdate * 1000));
        timeline.setOnFinished(event -> action.run());
    }

    private void updateProgressBar() {
        // updates progressBar
        if (progressBar != null) {
            progressBar.setProgress(progress);
            progressBar.setStyle("-fx-accent: " + colorForProgress() + ";");
        }
    }

    private void updateProgressIndicator() {
        //updates progressIndicator
        if (progressIndicator != null) {
            progressIndicator.setProgress(progress);
            progressIndicator.setStyle("-fx-accent: " + colorForProgress() + ";");
        }
    }

    private String colorForProgress() {
        // creates a color based on the progress
        // p=0 → green (#00ff00), p=0.5 → yellow (#ffff00), p=1 → red (#ff0000)
        double p = Math.min(1.0, Math.max(0.0, progress));
        int red = (int) (255 * p);
        int green = (int) (255 * (1 - p));
        return String.format("#%02x%02x00", red, green);
    }

    /**
     * Returns a javafx ProgressBar displaying the timers progress.
     * If this is the first call of this function it will int a new ProgressBar.
     * Returns the same Object for all further calls.
     *
     * @return returns a ProgressBar displaying the timers progress
     */
    public ProgressBar getProgressBar() {
        if (progressBar == null) {
            // setup progressBar
            progressBar = new ProgressBar();
            progressBar.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/de/uniks/stp25/styles/timers.css")).toExternalForm());
            //progressBar.getStyleClass().add("timer-progress-bar");
        }
        return progressBar;
    }

    /**
     * Returns a javafx ProgressIndicator displaying the timers progress.
     * If this is the first call of this function it will int a new ProgressIndicator.
     * Returns the same Object for all further calls.
     *
     * @return returns a ProgressIndicator displaying the timers progress
     */
    public ProgressIndicator getProgressIndicator() {
        if (progressIndicator == null) {
            // setup getProgressIndicator
            progressIndicator = new ProgressIndicator();
            progressIndicator.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/de/uniks/stp25/styles/timers.css")).toExternalForm());
            //progressIndicator.getStyleClass().add("timer-progress-indicator");
        }
        return progressIndicator;
    }


    /**
     * Starts the timer and animation.
     * This is an asynchronous call, the Animation may not start immediately.
     */
    public void start() {
        if (progress >= 1) {
            progress = 0.0;
            updateProgressBar();
            updateProgressIndicator();
        }
        timeline.play();
    }

    /**
     * Stops the timer and animation. This will reset the progress.
     * This is an asynchronous call, the Animation may not stop immediately.
     */
    public void stop() {
        timeline.stop();
        progress = 0.0;
        updateProgressBar();
        updateProgressIndicator();
    }

    /**
     * Pauses the timer and animation.
     * This is an asynchronous call, the Animation may not pause immediately.
     */
    public void pause() {
        timeline.pause();
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    public void setAction(Runnable action) {
        this.action = action;
    }

    public double getProgress() {
        return progress;
    }

    public double getDuration() {
        return duration;
    }

    public Runnable getAction() {
        return action;
    }
}
