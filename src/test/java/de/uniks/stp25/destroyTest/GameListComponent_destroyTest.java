package de.uniks.stp25.destroyTest;

import de.uniks.stp25.App;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.GameListCreateGameComponent;
import de.uniks.stp25.ws.EventListener;
import de.uniks.stp25.ws.MockSubscriber;
import javafx.application.Platform;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class GameListComponent_destroyTest {

    GameListComponent component;
    StackPane root;

//    @BeforeAll
//    static void setupJavaFX() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.startup(latch::countDown);
//        latch.await(1, TimeUnit.SECONDS);
//    }

    @BeforeEach
    void setUp() {
        component = new GameListComponent();
        root = new StackPane();
        component.rootPane = root;
        component.gameBox = new VBox();
        component.container = new StackPane();
        component.loadingIndicator = new ProgressIndicator();
        component.gameList = new ListView<>();

        component.gameListCreateGameCom = new GameListCreateGameComponent();
        root.getChildren().add(component.gameListCreateGameCom);

        // Dummy SubComponent
        component.subscriber = new MockSubscriber(); // custom class that sets a boolean when dispose() is called
    }

    @Test
    void destroyShouldResetUIStateAndResources() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            component.destroy();
            latch.countDown();
        });

        assertTrue(latch.await(1, TimeUnit.SECONDS));

        // subscriber disposed
        assertTrue(((MockSubscriber) component.subscriber).isDisposed());

        // UI reset
        assertEquals(0.0, component.loadingIndicator.getProgress(), 0.01);
        assertFalse(component.loadingIndicator.isVisible());
        assertNull(component.gameList.getItems());
        assertNull(component.gameList.getCellFactory());

        // gameListCreateGameComponent removed
        assertFalse(root.getChildren().contains(component.gameListCreateGameCom));
    }
}
