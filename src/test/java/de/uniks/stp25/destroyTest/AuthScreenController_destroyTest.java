package de.uniks.stp25.destroyTest;

import de.uniks.stp25.controller.AuthScreenController;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.App;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.*;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthScreenController_destroyTest {

    private AuthScreenController controller;
    AuthService authServiceMock;
    BehaviorSubject<String> usernameSubject;
    private TokenStorage tokenStorageMock;
    private App dummyApp;

    @BeforeAll
    static void initToolkit() throws InterruptedException {
        final var latch = new java.util.concurrent.CountDownLatch(1);
        Platform.startup(() -> latch.countDown());
        latch.await();
    }

    @BeforeEach
    void setUp() {
        authServiceMock = mock(AuthService.class);
        tokenStorageMock = mock(TokenStorage.class);

        // Beispiel für einen Observable-Stream, der ein BehaviorSubject simuliert
        usernameSubject = BehaviorSubject.create();
         doReturn(usernameSubject).when(authServiceMock).getUsernameObserver();

        controller = new AuthScreenController(dummyApp);
        controller.authService = authServiceMock;
        controller.tokenStorage = tokenStorageMock;

        // UI-Elemente manuell setzen
        controller.container = new VBox();
        controller.root = new StackPane();
        controller.background = new ImageView();
        controller.loginButton = new Button();
        controller.signUpButton = new Button();

        controller.render();

        // Wir speichern das Subscription-Objekt, um später zu prüfen, ob es disposed wurde
    }

    @Test
    void testDestroy_disposesSubscriptionAndRemovesHandlersAndSubcomponents() {
        // VOR destroy: subscription sollte aktiv sein
        assertNotNull(controller.usernameObserverSubscription);
        assertFalse(controller.usernameObserverSubscription.isDisposed());

        // Buttons haben Event-Handler (wegen render gesetzt)
        assertNotNull(controller.loginButton.getOnAction());
        assertNotNull(controller.signUpButton.getOnAction());

        // Buttons haben Mouse Listener
        assertNotNull(controller.loginButton.getOnMouseEntered());
        assertNotNull(controller.signUpButton.getOnMouseEntered());

        // Subcomponents evtl. im Container? (je nachdem was render gemacht hat)
        // Test: Füge manuell Subcomponent zum container (simuliert z.B. LoginComponent)
        controller.container.getChildren().add(controller.loginComponent);

        controller.destroy();

        // Nach destroy: Subscription disposed?
        assertTrue(controller.usernameObserverSubscription.isDisposed());

        // Event-Handler entfernt?
        assertNull(controller.loginButton.getOnAction());
        assertNull(controller.signUpButton.getOnAction());

        // Mouse Listener entfernt?
        assertNull(controller.loginButton.getOnMouseEntered());
        assertNull(controller.signUpButton.getOnMouseEntered());

        // Subcomponents entfernt?
        assertFalse(controller.container.getChildren().contains(controller.loginComponent));
        assertFalse(controller.container.getChildren().contains(controller.signUpComponent));
    }
}
