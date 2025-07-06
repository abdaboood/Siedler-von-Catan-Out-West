//package de.uniks.stp25.component;
//
//import de.uniks.stp25.api.MessagesApi;
//import de.uniks.stp25.api.UsersApi;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import de.uniks.stp25.api.dto.Message;
//import de.uniks.stp25.api.dto.UserDto;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.observers.TestObserver;
//import javafx.application.Platform;
//import javafx.geometry.Pos;
//import javafx.scene.control.Button;
//import javafx.scene.control.Label;
//import javafx.scene.layout.VBox;
//import javafx.scene.text.TextAlignment;
//import javafx.scene.text.TextFlow;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.Spy;
//import org.mockito.junit.jupiter.MockitoExtension;
//import retrofit2.Response;
//
//import java.util.Objects;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.atomic.AtomicReference;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class GroupChatMessageComponentTest {
//    @Mock
//    MessagesApi messagesApi;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    public UsersApi usersApi;
//    @Spy
//    Subscriber subscriber;
//    //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//    GameSettingsDto dummySettings = new GameSettingsDto(3,10);
//    GroupChatMessageComponent component = new GroupChatMessageComponent();
//    GameDto gameDto = new GameDto(null, null, "gameId", "game", "user", 2, false, dummySettings);
//    Message message = new Message(null, null, "1", "user", "Hallo");
//    UserDto user = new UserDto("user", null, "password");
//    Response<UserDto> getUserResponse = Response.success(user);
//    Response<Void> deleteMessagerResponse = Response.success(null);
//
//    TestObserver testObserver = new TestObserver();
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
//
//    @BeforeEach
//    public void setup() {
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
//        lenient().when(tokenStorage.getUserId()).thenReturn("user");
//        lenient().when(usersApi.getUser(anyString(), anyString())).thenReturn(Observable.just(getUserResponse));
//        lenient().when(messagesApi.deleteMessageGames(anyString(), anyString())).thenReturn(Observable.just(deleteMessagerResponse));
//
//        //insert mocks
//        component.tokenStorage = this.tokenStorage;
//        component.subscriber = this.subscriber;
//        component.messagesApi = this.messagesApi;
//        component.usersApi = this.usersApi;
//        component.gameDto = this.gameDto;
//
//        //initialise fxml components
//        component.deleteMsgButton = new Button();
//        component.senderLabel = new Label();
//        component.messageTextFlow = new TextFlow();
//        component.messageContainer = new VBox();
//
//        testObserver = component.senderName.test();
//    }
//
//    @Test
//    void setItemsWithCurrentUserTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        assertTrue(component.messageTextFlow.getChildren().isEmpty());
//
//        component.setItem(message);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertEquals(1, component.messageTextFlow.getChildren().size());
//            verify(component.usersApi, times(1)).getUser(anyString(), anyString());
//
//            //since the current-user is the sender of the message
//            assertTrue(component.deleteMsgButton.isVisible());
//            assertEquals(component.messageContainer.getAlignment(), Pos.CENTER_RIGHT);
//            assertEquals(component.messageTextFlow.getTextAlignment(), TextAlignment.RIGHT);
//
//            testObserver.assertValue(this.user.name());
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//    }
//
//    @Test
//    void setItemsWithOtherUserTest() {
//        lenient().when(tokenStorage.getUserId()).thenReturn("user2");
//
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        assertTrue(component.messageTextFlow.getChildren().isEmpty());
//
//        component.setItem(message);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertEquals(1, component.messageTextFlow.getChildren().size());
//            verify(component.usersApi, times(1)).getUser(anyString(), anyString());
//
//            //since the current-user is the sender of the message
//            assertFalse(component.deleteMsgButton.isVisible());
//            assertEquals(component.messageContainer.getAlignment(), Pos.CENTER_LEFT);
//            assertEquals(component.messageTextFlow.getTextAlignment(), TextAlignment.LEFT);
//
//            testObserver.assertValue(this.user.name());
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//    }
//
//    @Test
//    void deleteMessageTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        component.message = this.message;
//        component.deleteMessage();
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            verify(component.messagesApi, times(1)).deleteMessageGames(anyString(), anyString());
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//
//    }
//
//    @Test
//    void closeTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        component.setItem(message);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            component.onClose();
//            assertTrue(component.messageTextFlow.getChildren().isEmpty());
//            assertFalse(component.deleteMsgButton.isVisible());
//            assertTrue(component.deleteMsgButton.isDisable());
//            assertTrue(Objects.isNull(component.message));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//    }
//
//
//}
