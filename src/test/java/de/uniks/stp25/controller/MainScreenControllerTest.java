package de.uniks.stp25.controller;

import de.uniks.stp25.component.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;


import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class MainScreenControllerTest {
    @Mock
    TokenStorage tokenStorage;
    @Mock
    EventListener eventListener;
    @Spy
    Subscriber subscriber;
    MainScreenController mainScreenController = new MainScreenController();
    GameListComponent gameListComponent = new GameListComponent();
    MainScreenSettingsComponent mainScreenSettingsComponent = new MainScreenSettingsComponent();
    LogoutComponent logoutComponent = new LogoutComponent();
    OnlineUserComponent onlineUserComponent = new OnlineUserComponent();
    ChatComponent chatComponent = new ChatComponent();
    MusicSettingComponent musicSettingComponent = new MusicSettingComponent(null);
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

    @BeforeEach
    void setup() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException e) {
//            e.printStackTrace();
//        }
        mainScreenController.tokenStorage = this.tokenStorage;
        mainScreenController.eventListener = this.eventListener;
        mainScreenController.subscriber = this.subscriber;
        mainScreenController.gameListComponent = this.gameListComponent;
        mainScreenController.mainScreenSettingsCom = this.mainScreenSettingsComponent;
        mainScreenController.logoutComponent = this.logoutComponent;
        mainScreenController.onlineUsersComponent = this.onlineUserComponent;
        mainScreenController.chatComponent = this.chatComponent;
        mainScreenController.musicSettingComponent = this.musicSettingComponent;

        mainScreenController.lobby = new VBox();
        mainScreenController.vid = new MediaView();
        mainScreenController.rootPane = new StackPane();
        mainScreenController.mainBox = new VBox();
        mainScreenController.onlineUsersList = new VBox();
        mainScreenController.container = new StackPane();
        mainScreenController.chatBox = new VBox();
        mainScreenController.musicContainer = new HBox();
        mainScreenController.blurGroup = new StackPane();
        mainScreenController.popupLayer = new StackPane();
    }

    @Test
    void initializationTest() {

        assertFalse(mainScreenController.container.getChildren().contains(gameListComponent));
        assertFalse(mainScreenController.onlineUsersList.getChildren().contains(onlineUserComponent));
        assertFalse(mainScreenController.chatBox.getChildren().contains(chatComponent));
        assertFalse(mainScreenController.musicContainer.getChildren().contains(musicSettingComponent));

        mainScreenController.render();

        //gameListComponent should be added to container
        assertTrue(mainScreenController.container.getChildren().contains(gameListComponent));
        //onlineUsersComponent should be added to onlineUsersList
        assertTrue(mainScreenController.onlineUsersList.getChildren().contains(onlineUserComponent));

        assertTrue(mainScreenController.chatBox.getChildren().contains(chatComponent));
        assertTrue(mainScreenController.musicContainer.getChildren().contains(musicSettingComponent));

    }

    @Test
    void logoutTest() {
        assertFalse(mainScreenController.popupLayer.getChildren().contains(logoutComponent));
        assertFalse(mainScreenController.blurGroup.isDisabled());
        assertNull(mainScreenController.blurGroup.getEffect());

        mainScreenController.logout();

        assertTrue(mainScreenController.popupLayer.getChildren().contains(logoutComponent));
//        assertTrue(mainScreenController.blurGroup.isDisabled());
//        assertNotNull(mainScreenController.blurGroup.getEffect());
    }

}
