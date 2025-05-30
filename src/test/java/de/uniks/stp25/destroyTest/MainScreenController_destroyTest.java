package de.uniks.stp25.destroyTest;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.component.ChatComponent;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.MainScreenSettingsComponent;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class MainScreenController_destroyTest {

//    private MainScreenController controller;
//    private Subscriber subscriberMock;
//    private StackPane container;
//    private VBox chatBox;
//    private StackPane rootPane;
//
////    @BeforeAll
////    static void initToolkit() throws InterruptedException {
////        CountDownLatch latch = new CountDownLatch(1);
////        Platform.startup(latch::countDown);
////        latch.await();
////    }
//
//    @BeforeEach
//    void setUp() {
//        controller = new MainScreenController();
//
//        // Mock Services
//        controller.app = mock(App.class);
//        controller.tokenStorage = mock(TokenStorage.class);
//        controller.eventListener = mock(EventListener.class);
//        controller.pioneersApiService = mock(PioneersApiService.class);
//        controller.subscriber = mock(Subscriber.class);
//
//        // Mock SubComponents
//        controller.gameListComponent = new GameListComponent();
//        controller.chatComponent = new ChatComponent();
//        controller.mainScreenSettingsCom = new MainScreenSettingsComponent();
//
//        // UI Setup
//        controller.container = container = new StackPane();
//        controller.chatBox = chatBox = new VBox();
//        controller.rootPane = rootPane = new StackPane();
//        VBox mainBox;
//        controller.mainBox = new VBox();
//
//        controller.onlineUsersList = new ListView<>();
//        controller.loadingIndicator = new ProgressIndicator();
//
//        // Add subcomponents to simulate rendering
//        container.getChildren().add(controller.gameListComponent);
//        chatBox.getChildren().add(controller.chatComponent);
//        rootPane.getChildren().add(controller.mainScreenSettingsCom);
//
//        // Simulate background thread running
//        controller.loaderThread = new Thread(() -> {
//            try {
//                Thread.sleep(5000);
//            } catch (InterruptedException ignored) {}
//        });
//        controller.loaderThread.start();
//        controller.stopLoader.set(false);
//
//        // Simulate a Disposable
//        controller.userListSubscription = mock(Disposable.class);
//        when(controller.userListSubscription.isDisposed()).thenReturn(false);
//    }
//
//    @Test
//    void testDestroy() throws InterruptedException {
//        // WHEN
//        controller.destroy();
//
//        // THEN
//        verify(controller.subscriber).dispose();
//        verify(controller.userListSubscription).dispose();
//
//        // UI cleanup
//        assertFalse(container.getChildren().contains(controller.gameListComponent));
//        assertFalse(chatBox.getChildren().contains(controller.chatComponent));
//        assertFalse(rootPane.getChildren().contains(controller.mainScreenSettingsCom));
//
//        assertNull(controller.onlineUsersList.getItems());
//        assertNull(controller.onlineUsersList.getCellFactory());
//
//        // Effects reset
//        assertFalse(controller.mainBox.isDisable());
//        assertNull(controller.mainBox.getEffect());
//
//        // Thread stopped
//        controller.loaderThread.join(1000); // max 1s warten
//        assertFalse(controller.loaderThread.isAlive());
//    }
}
