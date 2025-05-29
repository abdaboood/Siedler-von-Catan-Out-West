package de.uniks.stp25.destroyTest;

import de.uniks.stp25.component.JoinGameComponent;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JoinGameComponent_destroyTest {

    JoinGameComponent component;
    StackPane root;
//
//    @BeforeAll
//    static void initFX() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.startup(latch::countDown);
//        latch.await();
//    }

    @BeforeEach
    void setUp() {
        component = new JoinGameComponent();
        root = new StackPane();
        component.rootPane = root;
        root.getChildren().add(component);

        // Set up fake Disposable
        component.joinGameSubscription = new Disposable() {
            boolean disposed = false;

            @Override
            public void dispose() {
                disposed = true;
            }

            @Override
            public boolean isDisposed() {
                return disposed;
            }
        };
    }

    @Test
    void testDestroyDisposesAndRemovesFromRoot() throws InterruptedException {
        assertFalse(component.joinGameSubscription.isDisposed());
        assertTrue(root.getChildren().contains(component));

        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            component.destroy(); // ruft intern wieder Platform.runLater auf
            latch.countDown();   // wir warten, dass *dieses* runLater fertig ist
        });

        assertTrue(latch.await(2, TimeUnit.SECONDS)); // warten, bis destroy() AUFGEFÜHRT wurde

        assertTrue(component.joinGameSubscription.isDisposed());

        // nun erneut warten, damit das innere runLater in destroy() auch durch ist
        Thread.sleep(500);

        Platform.runLater(() -> assertFalse(root.getChildren().contains(component)));
    }
}
