package de.uniks.stp25.destroyTest;

import de.uniks.stp25.App;
import de.uniks.stp25.component.LoginComponent;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.component.SignUpComponent;
import de.uniks.stp25.controller.AuthScreenController;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.MusicService;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.subjects.PublishSubject;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class AuthScreenController_destroyTest {

    private AuthScreenController controller;
    private AuthService authServiceMock;
    private SignUpComponent component;

    //Bei Durchführen nur von Destroy tests Auskommentar weg machen
//    @BeforeAll
//    static void initToolkit() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.startup(latch::countDown);
//        latch.await();
//    }

    @BeforeEach
    void setUp() {
        App dummyApp = mock(App.class);

        AuthService authServiceMock = mock(AuthService.class);
        TokenStorage tokenStorageMock = mock(TokenStorage.class);

        PublishSubject<String> usernameSubject = PublishSubject.create();
        when(authServiceMock.getUsernameObserver()).thenReturn(usernameSubject);


        controller = new AuthScreenController(dummyApp);
        controller.authService = authServiceMock;
        controller.tokenStorage = tokenStorageMock;

        // UI-Elemente manuell setzen
        controller.container = new VBox();
        controller.root = new StackPane();
        controller.background = new ImageView();
        controller.loginButton = new Button();
        controller.signUpButton = new Button();
        controller.musicContainer = new HBox();
        controller.vid = new MediaView();

        controller.musicSettingComponent = new MusicSettingComponent(new MusicService());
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
        controller.loginComponent = new LoginComponent(); // oder deine echte Komponente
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