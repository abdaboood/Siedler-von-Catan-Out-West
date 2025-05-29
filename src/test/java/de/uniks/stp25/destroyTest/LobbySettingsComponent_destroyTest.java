package de.uniks.stp25.destroyTest;

import de.uniks.stp25.component.LobbySettingsComponent;
import javafx.application.Platform;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

class LobbySettingsComponent_destroyTest {

    LobbySettingsComponent component;

//    @BeforeAll
//    static void initFX() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.startup(latch::countDown); // Startet JavaFX Toolkit
//        latch.await();
//    }

    @BeforeEach
    void setUp() {
        component = new LobbySettingsComponent();

        // Simuliere UI-Struktur
        component.rootPane = new StackPane();
        component.lobbyBox = new VBox();
        component.showPasswordCheckBox = new CheckBox();

        // Platziere das Component im Parent-Container
        component.rootPane.getChildren().add(component);
        component.lobbyBox.setDisable(true);
        component.lobbyBox.setEffect(new javafx.scene.effect.BoxBlur());

        // Simuliere einen Event Handler
        component.showPasswordCheckBox.setOnAction(event -> System.out.println("Clicked"));
    }

    @Test
    void testDestroyRemovesSelfAndResetsUI() {
        // Preconditions
        assertTrue(component.rootPane.getChildren().contains(component));
        assertTrue(component.lobbyBox.isDisable());
        assertNotNull(component.lobbyBox.getEffect());
        assertNotNull(component.showPasswordCheckBox.getOnAction());

        // WHEN
        Platform.runLater(() -> {
            component.destroy();

            // THEN
            assertFalse(component.rootPane.getChildren().contains(component));
            assertFalse(component.lobbyBox.isDisable());
            assertNull(component.lobbyBox.getEffect());
            assertNull(component.showPasswordCheckBox.getOnAction());
        });
    }
}
