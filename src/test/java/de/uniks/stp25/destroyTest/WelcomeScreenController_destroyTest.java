package de.uniks.stp25.destroyTest;

import de.uniks.stp25.App;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.controller.WelcomeScreenController;
import de.uniks.stp25.service.MusicService;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class WelcomeScreenController_destroyTest {

    //Bei Durchführen nur von Destroy tests Auskommentar weg machen

    @BeforeAll
    public static void initJfxToolkit() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }
    private WelcomeScreenController controller;

    @BeforeEach
    void setUp() {
        controller = new WelcomeScreenController();

        // UI-Elemente anlegen
        controller.pressAnyButton = new Button();
        controller.container = new VBox();
        controller.root = new StackPane();
        controller.background = new ImageView();
        controller.musicContainer = new HBox();
        controller.vid = new MediaView();

        controller.musicSettingComponent = new MusicSettingComponent(mock(MusicService.class));

        controller.render();
    }

    @Test
    void testDestroy_stopsDelayAndRemovesListeners() {
        assertNotNull(controller.delay);
        assertNotNull(controller.pressAnyButton.getOnAction());

        controller.destroy();

        assertNull(controller.pressAnyButton.getOnAction());
        assertNull(controller.pressAnyButton.getOnKeyPressed());
        assertEquals(javafx.animation.Animation.Status.STOPPED, controller.delay.getStatus());
    }
}