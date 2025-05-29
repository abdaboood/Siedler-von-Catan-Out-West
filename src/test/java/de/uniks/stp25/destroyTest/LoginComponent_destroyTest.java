package de.uniks.stp25.destroyTest;

import de.uniks.stp25.App;
import de.uniks.stp25.component.LoginComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.subjects.PublishSubject;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginComponent_destroyTest {

    private AuthService authServiceMock;
    private TokenStorage tokenStorageMock;
    private App dummyApp;
    private LoginComponent component;

//   Bei Durchführen nur von Destroy tests Auskommentar weg machen

//    @BeforeAll
//    static void initToolkit() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.startup(latch::countDown);
//        latch.await();
//    }

    @BeforeEach
    void setUp() {
        dummyApp = mock(App.class);

        AuthService authServiceMock = mock(AuthService.class);
        tokenStorageMock = mock(TokenStorage.class);

        // Mock observables for render
        PublishSubject<String> usernameSubject = PublishSubject.create();
        when(authServiceMock.getUsernameObserver()).thenReturn(usernameSubject);

        PublishSubject<String> passwordSubject = PublishSubject.create();
        when(authServiceMock.getPasswordErrorObserver()).thenReturn(passwordSubject);

        PublishSubject<String> repeatPasswordSubject = PublishSubject.create();
        when(authServiceMock.getRepeatPasswordErrorObserver()).thenReturn(repeatPasswordSubject);

        component = new LoginComponent();
        component.authService = authServiceMock;

        // Setup FXML fields manually (simulate FXML load)
        component.returnButton = new javafx.scene.control.Button();
        component.loginButton = new javafx.scene.control.Button();
        component.usernameField = new javafx.scene.control.TextField();
        component.passwordField = new javafx.scene.control.PasswordField();

        // Trigger render setup
        component.render();
    }

    @Test
    void testDestroy_disposesSubscriptionsAndRemovesHandlers() {
        // Precondition: EventHandler & subscriptions exist
        assertNotNull(component.loginButton.getOnAction());
        assertNotNull(component.returnButton.getOnAction());

        // Run destroy
        component.destroy();

        // EventHandlers should be removed
        assertNull(component.loginButton.getOnAction());
        assertNull(component.returnButton.getOnAction());

        // Subscriptions should be disposed
        assertTrue(component.subscriptions.isDisposed() || component.subscriptions.size() == 0);
    }

    @Test
    void testEventHandlersDoNothingAfterDestroy() {
        // Attach a spy handler
        EventMarker marker = new EventMarker();
        component.loginButton.setOnAction(marker::handleAction);

        component.destroy();

        // Simulate events (should NOT trigger handlers)
        assertDoesNotThrow(() -> component.loginButton.fire());

        // Ensure they were not called
        assertFalse(marker.actionCalled);
        assertFalse(marker.mouseCalled);
    }

    static class EventMarker {
        boolean actionCalled = false;
        boolean mouseCalled = false;

        void handleAction(ActionEvent e) {
            actionCalled = true;
        }

        void handleMouse(MouseEvent e) {
            mouseCalled = true;
        }
    }
}