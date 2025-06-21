//package de.uniks.stp25.destroyTest;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.component.SignUpComponent;
//import de.uniks.stp25.service.AuthService;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.subjects.PublishSubject;
//import javafx.application.Platform;
//import javafx.event.ActionEvent;
//import javafx.scene.input.MouseEvent;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.concurrent.CountDownLatch;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.when;
//
//class SignUpComponent_destroyTest {
//
//    private AuthService authServiceMock;
//    private TokenStorage tokenStorageMock;
//    private App dummyApp;
//    private SignUpComponent component;
//
////  Bei Durchführen nur von Destroy tests Auskommentar weg machen
//
//    @BeforeAll
//    public static void initJfxToolkit() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException e) {
//            e.printStackTrace();
//        }
//    }
//    @BeforeEach
//    void setUp() {
//        dummyApp = mock(App.class);
//
//        AuthService authServiceMock = mock(AuthService.class);
//        tokenStorageMock = mock(TokenStorage.class);
//
//        // Mock observables for render
//        PublishSubject<String> usernameSubject = PublishSubject.create();
//        when(authServiceMock.getUsernameObserver()).thenReturn(usernameSubject);
//
//        PublishSubject<String> passwordSubject = PublishSubject.create();
//        when(authServiceMock.getPasswordErrorObserver()).thenReturn(passwordSubject);
//
//        PublishSubject<String> repeatPasswordSubject = PublishSubject.create();
//        when(authServiceMock.getRepeatPasswordErrorObserver()).thenReturn(repeatPasswordSubject);
//
//        component = new SignUpComponent();
//        component.authService = authServiceMock;
//
//        // Setup FXML fields manually (simulate FXML load)
//        component.returnButton = new javafx.scene.control.Button();
//        component.signUpButton = new javafx.scene.control.Button();
//        component.leftLabel = new javafx.scene.control.Label();
//        component.rightLabel = new javafx.scene.control.Label();
//        component.usernameField = new javafx.scene.control.TextField();
//        component.passwordField = new javafx.scene.control.PasswordField();
//        component.repeatPasswordField = new javafx.scene.control.PasswordField();
//        component.avatarImageView = new javafx.scene.image.ImageView();
//
//        // Trigger render setup
//        component.render();
//        component.setAvatarImageView();
//    }
//
//    @Test
//    void testDestroy_disposesSubscriptionsAndRemovesHandlers() {
//        // Precondition: EventHandler & subscriptions exist
//        assertNotNull(component.signUpButton.getOnAction());
//        assertNotNull(component.returnButton.getOnAction());
//        assertNotNull(component.leftLabel.getOnMouseClicked());
//        assertNotNull(component.rightLabel.getOnMouseClicked());
//
//        // Run destroy
//        component.destroy();
//
//        // EventHandlers should be removed
//        assertNull(component.signUpButton.getOnAction());
//        assertNull(component.returnButton.getOnAction());
//        assertNull(component.leftLabel.getOnMouseClicked());
//        assertNull(component.rightLabel.getOnMouseClicked());
//
//        // Subscriptions should be disposed
//        assertTrue(component.subscriptions.isDisposed() || component.subscriptions.size() == 0);
//    }
//
//    @Test
//    void testEventHandlersDoNothingAfterDestroy() {
//        // Attach a spy handler
//        EventMarker marker = new EventMarker();
//        component.signUpButton.setOnAction(marker::handleAction);
//        component.leftLabel.setOnMouseClicked(marker::handleMouse);
//
//        component.destroy();
//
//        // Simulate events (should NOT trigger handlers)
//        assertDoesNotThrow(() -> component.signUpButton.fire());
//        assertDoesNotThrow(() -> component.leftLabel.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED,
//                0, 0, 0, 0, null, 0, false, false, false, false,
//                false, false, false, false, false, false, null)));
//
//        // Ensure they were not called
//        assertFalse(marker.actionCalled);
//        assertFalse(marker.mouseCalled);
//    }
//
//    static class EventMarker {
//        boolean actionCalled = false;
//        boolean mouseCalled = false;
//
//        void handleAction(ActionEvent e) {
//            actionCalled = true;
//        }
//
//        void handleMouse(MouseEvent e) {
//            mouseCalled = true;
//        }
//    }
//}
