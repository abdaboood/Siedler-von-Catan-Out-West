package de.uniks.stp25.destroyTest;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.AuthScreenController;
import de.uniks.stp25.service.AuthService;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.subjects.PublishSubject;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthScreenController_destroyTest {

    private AuthScreenController controller;
    private PublishSubject<String> usernameSubject;
    private Disposable subscription;

    @BeforeAll
    static void initToolkit() throws InterruptedException {
        var latch = new java.util.concurrent.CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await();
    }

    @BeforeEach
    void setUp() {
        controller = new AuthScreenController(mock(App.class));
        controller.container = new VBox();
        controller.root = new StackPane();
        controller.background = new ImageView();

        controller.loginButton = new Button();
        controller.signUpButton = new Button();

        // Mock AuthService und usernameObserver
        usernameSubject = PublishSubject.create();
        AuthService authServiceMock = mock(AuthService.class);
        when(authServiceMock.getUsernameObserver()).thenReturn(usernameSubject);
        controller.authService = authServiceMock;

        // Render initialisiert u.a. das Abo
        Platform.runLater(() -> {
            controller.render();
        });
    }

    @Test
    void testDestroy_disposesSubscriptionAndRemovesListeners() throws InterruptedException {
        // Warte, dass Platform.runLater ausgeführt wurde
        Thread.sleep(100); // kurz warten für UI-Thread (alternativ bessere Sync)

        // Die Subscription ist nicht null und nicht disposed
        assertNotNull(controller.usernameObserverSubscription);
        assertFalse(controller.usernameObserverSubscription.isDisposed());

        // Event-Handler sind gesetzt
        assertNotNull(controller.loginButton.getOnAction());
        assertNotNull(controller.signUpButton.getOnAction());

        // destroy() aufrufen
        Platform.runLater(() -> {
            controller.destroy();
        });

        Thread.sleep(100); // kurz warten für UI-Thread

        // Subscription sollte disposed sein
        assertTrue(controller.usernameObserverSubscription.isDisposed());

        // Subkomponenten sollten nicht mehr im Container sein
        assertFalse(controller.container.getChildren().contains(controller.loginComponent));
        assertFalse(controller.container.getChildren().contains(controller.signUpComponent));

        // Event-Handler sollten entfernt sein
        assertNull(controller.loginButton.getOnAction());
        assertNull(controller.signUpButton.getOnAction());

        // MouseListener sollten entfernt sein
        assertNull(controller.loginButton.getOnMouseEntered());
        assertNull(controller.loginButton.getOnMouseExited());
        assertNull(controller.signUpButton.getOnMouseEntered());
        assertNull(controller.signUpButton.getOnMouseExited());
    }
}
