package de.uniks.stp25.destroyTest;

import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.controller.WelcomeScreenController;
import de.uniks.stp25.service.MusicService;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.media.MediaView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

class WelcomeScreenController_destroyTest {

    //Bei Durchführen nur von Destroy tests Auskommentar weg machen

//    @BeforeAll
//    static void initToolkit() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.startup(latch::countDown);
//        latch.await();
//    }

    private WelcomeScreenController controller;

    @BeforeEach
    void setUp() {
        controller = new WelcomeScreenController();

        // UI-Elemente anlegen
        controller.pressAnyButton = new Button();
        controller.container = new javafx.scene.layout.VBox();
        controller.root = new javafx.scene.layout.StackPane();
        controller.background = new javafx.scene.image.ImageView();
        controller.musicContainer = new HBox();
        controller.vid = new MediaView();

        controller.musicSettingComponent = new MusicSettingComponent(new MusicService());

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