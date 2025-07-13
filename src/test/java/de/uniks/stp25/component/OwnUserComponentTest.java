package de.uniks.stp25.component;

import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.controlsfx.control.ToggleSwitch;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OwnUserComponentTest {

    @Mock
    GameMembersApi gameMembersApi;
    @Mock
    UsersApi usersApi;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    Subscriber subscriber;
    @Mock
    EventListener eventListener;

    OwnUserComponent component;

    @BeforeAll
    static void setupFx() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    void setUp() {
        component = new OwnUserComponent();
        component.gameMembersApi = gameMembersApi;
        component.usersApi = usersApi;
        component.tokenStorage = tokenStorage;
        component.subscriber = subscriber;
        component.eventListener = eventListener;

        component.userName = new Label();
        component.readyButton = new ToggleSwitch();
        component.meAvatar = new ImageView();
        component.colorPicker = new ColorPicker();
        component.avatarBackGround = new StackPane();
    }


    @Test
    void testRenderSetsInitialUI() {
        component.render();
        assertEquals("me", component.userName.getText());
        assertTrue(component.userName.getStylesheets().contains("de/uniks/stp25/fonts/style.css"));
        assertTrue(component.userName.getStyleClass().contains("labels"));
        assertEquals(javafx.scene.paint.Color.BLACK, component.userName.getTextFill());
    }

    @Test
    void testInitializeSetsUpColorPickerAndReadyButton() {
        component.initialize();
        assertNotNull(component.colorPicker.getOnAction());
        assertNotNull(component.readyButton.getOnMouseClicked());
        assertTrue(component.readyButton.isDisabled());
        assertTrue(component.readyButton.getStylesheets().contains("de/uniks/stp25/fonts/style.css"));
        assertTrue(component.readyButton.getStyleClass().contains("labels"));
    }

    @Test
    void testDestroyDisposesDisposablesAndSubscriber() {
        component.destroy();
        verify(subscriber).dispose();
    }
}