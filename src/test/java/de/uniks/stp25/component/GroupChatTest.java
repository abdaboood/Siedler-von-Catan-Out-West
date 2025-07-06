//package de.uniks.stp25.component;
//
//import de.uniks.stp25.api.MessagesApi;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import de.uniks.stp25.api.dto.Message;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.ws.Event;
//import de.uniks.stp25.ws.EventListener;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.subjects.BehaviorSubject;
//import io.reactivex.rxjava3.subjects.Subject;
//import javafx.application.Platform;
//import javafx.scene.control.Button;
//import javafx.scene.control.ListView;
//import javafx.scene.control.TextField;
//import javafx.scene.image.ImageView;
//import javafx.scene.layout.StackPane;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.Spy;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import javax.inject.Provider;
//import java.util.List;
//import java.util.Objects;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.atomic.AtomicReference;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class GroupChatTest {
//    final Subject<Event<Message>> messageSubject = BehaviorSubject.create();
//    @Mock
//    MessagesApi messagesApi;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    EventListener eventListener;
//    @Mock
//    public Provider<GroupChatMessageComponent> groupChatMessageComponentProvider;
//    @Mock
//    GroupChatMessageComponent groupChatMessageComponent;
//    @Spy
//    Subscriber subscriber;
//    //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//    GameSettingsDto dummySettings = new GameSettingsDto(3,10);
//    GroupChatComponent groupChatComponent = new GroupChatComponent();
//    GameDto gameDto = new GameDto(null, null, "gameId", "game", "user1", 2, false,dummySettings);
//    Message message1 = new Message(null, null, "1", "user1", "Hallo");
//    Message message2 = new Message(null, null, "2", "user2", "wie geht es dir");
//    Message message2Updated = new Message(null, null, "2", "user2", "was geht");
//    Message message3 = new Message(null, null, "3", "user2", "Hallo");
//    List<Message> messages = List.of(message1, message2);
//
//    Observable<List<Message>> getMessagesObservable = Observable.just(messages);
//    Observable<Message> createMessageObservable = Observable.just(message3);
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
//        lenient().when(tokenStorage.getUserId()).thenReturn("user1");
//        lenient().when(messagesApi.getChatMessagesGames(anyString())).thenReturn(getMessagesObservable);
//        lenient().when(messagesApi.createMessageGames(anyString(), anyString())).thenReturn(createMessageObservable);
//        lenient().doReturn(messageSubject).when(eventListener).listen("games." + gameDto._id() + ".messages.*.*", Message.class);
//        lenient().when(groupChatMessageComponentProvider.get()).thenReturn(groupChatMessageComponent);
//
//        //insert mocks
//        groupChatComponent.messagesApi = this.messagesApi;
//        groupChatComponent.tokenStorage = this.tokenStorage;
//        groupChatComponent.subscriber = this.subscriber;
//        groupChatComponent.eventListener = this.eventListener;
//        groupChatComponent.groupChatMessageComponentProvider = this.groupChatMessageComponentProvider;
//
//        //initialise fxml components
//        groupChatComponent.rootPane = new StackPane();
//        groupChatComponent.shootImageView = new ImageView();
//        groupChatComponent.messageField = new TextField();
//        groupChatComponent.chatList = new ListView();
//        groupChatComponent.exitButton = new Button();
//
//        groupChatComponent.rootPane.setVisible(true);
//        groupChatComponent.rootPane.setDisable(false);
//
//    }
//
//    @Test
//    void initializeTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        assertTrue(Objects.isNull(groupChatComponent.gameDto));
//        assertTrue(groupChatComponent.messages.isEmpty());
//
//        groupChatComponent.setItem(gameDto);
//
//        assertTrue(Objects.nonNull(groupChatComponent.gameDto));
//        verify(groupChatComponent.messagesApi, times(1)).getChatMessagesGames(anyString());
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertTrue(groupChatComponent.messages.containsAll(this.messages));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//    }
//
//    @Test
//    void createMessageTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        groupChatComponent.setItem(gameDto);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertFalse(groupChatComponent.messages.contains(message3));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//
//        Event<Message> messageEvent = new Event<>("games." + gameDto._id() + ".messages.*.created", message3);
//        messageSubject.onNext(messageEvent);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertTrue(groupChatComponent.messages.contains(message3));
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
//    void updateMessageTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        groupChatComponent.setItem(gameDto);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertTrue(groupChatComponent.messages.contains(message2));
//            assertTrue(groupChatComponent.messages.contains(message1));
//            assertFalse(groupChatComponent.messages.contains(message2Updated));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//
//        Event<Message> messageEvent = new Event<>("games." + gameDto._id() + ".messages.*.updated", message2Updated);
//        messageSubject.onNext(messageEvent);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertTrue(groupChatComponent.messages.contains(message2Updated));
//            assertTrue(groupChatComponent.messages.contains(message1));
//            assertFalse(groupChatComponent.messages.contains(message2));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//    }
//
//    @Test
//    void deleteMessageTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        groupChatComponent.setItem(gameDto);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertTrue(groupChatComponent.messages.contains(message1));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//
//        Event<Message> messageEvent = new Event<>("games." + gameDto._id() + ".messages.*.deleted", message1);
//        messageSubject.onNext(messageEvent);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertFalse(groupChatComponent.messages.contains(message1));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//    }
//
//    @Test
//    void refreshMessageTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        assertTrue(groupChatComponent.messages.isEmpty());
//
//        groupChatComponent.gameDto = this.gameDto;
//        groupChatComponent.refreshMessages();
//
//        verify(groupChatComponent.messagesApi, times(1)).getChatMessagesGames(anyString());
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertTrue(groupChatComponent.messages.containsAll(messages));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//    }
//
//    @Test
//    void sendMessageTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        groupChatComponent.setItem(gameDto);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertTrue(groupChatComponent.messages.containsAll(messages));
//            assertFalse(groupChatComponent.messages.contains(message3));
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        groupChatComponent.messageField.setText(message3.body());
//        groupChatComponent.sendMessage();
//
//        verify(groupChatComponent.messagesApi, times(1)).createMessageGames(anyString(), anyString());
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        try {
//            assertTrue(groupChatComponent.messageField.getText().isBlank());
//        } catch (Throwable t) {
//            error.set(t);
//        } finally {
//            latch.countDown();
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//    }
//
//    @Test
//    void exitTest() {
//        assertTrue(groupChatComponent.rootPane.isVisible());
//        assertFalse(groupChatComponent.rootPane.isDisabled());
//
//        groupChatComponent.exit();
//
//        assertTrue(groupChatComponent.rootPane.isDisabled());
//        assertFalse(groupChatComponent.rootPane.isVisible());
//
//    }
//
//
//}
