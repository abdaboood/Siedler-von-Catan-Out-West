//package de.uniks.stp25;
//
//import de.uniks.stp25.api.GroupsApi;
//import de.uniks.stp25.api.MessagesApi;
//import de.uniks.stp25.api.dto.Group;
//import de.uniks.stp25.api.dto.Message;
//import de.uniks.stp25.api.dto.User;
//import de.uniks.stp25.component.ChatComponent;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.ws.Event;
//import de.uniks.stp25.ws.EventListener;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.subjects.BehaviorSubject;
//import io.reactivex.rxjava3.subjects.Subject;
//import javafx.application.Platform;
//import javafx.fxml.FXML;
//import javafx.scene.control.Button;
//import javafx.scene.control.ListView;
//import javafx.scene.control.ProgressIndicator;
//import javafx.scene.control.TextField;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.Spy;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//public class ChatTest {
//    final Subject<Event<Group>> groupSubject = BehaviorSubject.create();
//    final Subject<Event<Message>> messageSubject = BehaviorSubject.create();
//    @Mock
//    GroupsApi groupsApi;
//    @Mock
//    MessagesApi messagesApi;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    EventListener eventListener;
//    @Spy
//    Subscriber subscriber;
//    @FXML
//    ListView<Message> chatList = new ListView<>();
//
//    Message message1 = new Message("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "user1", "group1", "Hello");
//    User otherUser = new User("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "user2", "Nima", "online", "avatar1.png");
//    User currentUser = new User("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "user1", "Haneen", "online", "avatar2.png");
//    Group group = new Group("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "group1", otherUser.name(), List.of(currentUser.name(), otherUser.name()));
//    List<Group> groups = List.of(group);
//
//    @BeforeAll
//    public static void initJfxToolkit() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException ignored) {
//        }
//    }
//
//    private ChatComponent createComponent() {
//        ChatComponent c = new ChatComponent();
//        c.tokenStorage = tokenStorage;
//        c.messagesApi = messagesApi;
//        c.eventListener = eventListener;
//        c.subscriber = subscriber;
//        c.chatList = chatList;
//
//        c.messageField = new TextField("Hello");
//        c.sendMessageButton = new Button();
//        c.sendMessageButton.setDisable(false);
//        c.loadingIndicator = new ProgressIndicator();
//
//        return c;
//    }
//
//    @BeforeEach
//    void setup() {
//        Mockito.lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
//        Mockito.lenient().when(tokenStorage.getUserId()).thenReturn(currentUser._id());
//
//        Mockito.lenient().when(groupsApi.getGroupsWithMember(otherUser._id()))
//                .thenReturn(Observable.just(groups));
//
//        Mockito.when(eventListener.listen(Mockito.startsWith("groups."), Mockito.eq(Group.class)))
//                .thenReturn(groupSubject);
//
//        Mockito.when(eventListener.listen(Mockito.startsWith("groups.group1.messages"), Mockito.eq(Message.class)))
//                .thenReturn(messageSubject);
//
//        Mockito.lenient().when(messagesApi.getChatMessages(group._id()))
//                .thenReturn(Observable.just(new ArrayList<>(List.of(message1))));
//    }
//
//    @Test
//    void testChatInitialization() throws Exception {
//        ChatComponent c = createComponent();
//
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            c.init();
//            c.render();
//            c.groups.setAll(groups);
//            c.loadChat(group);
//
//            latch.countDown();
//        });
//
//        assertTrue(latch.await(2, TimeUnit.SECONDS), "JavaFX Thread timeout");
//        Thread.sleep(300);
//
//        assertEquals(1, c.groups.size());
//        assertTrue(c.groups.containsAll(groups));
//        assertEquals(group, c.currentChatGroup);
//        assertEquals(1, c.chatList.getItems().size());
//    }
//
//
//    @Test
//    void websocketShouldAddNewMsgOnCreatedEvent() throws Exception {
//        ChatComponent c = createComponent();
//
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            c.init();
//            c.render();
//
//            c.groups.setAll(groups);
//            c.loadChat(group);
//
//            latch.countDown();
//        });
//
//        assertTrue(latch.await(2, TimeUnit.SECONDS));
//        Thread.sleep(300);
//
//        Message newMessage = new Message("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "123", "user1", "New message");
//        Event<Message> messageEvent = new Event<>("groups.group1.messages.*.created", newMessage);
//
//        Platform.runLater(() -> {
//            messageSubject.onNext(messageEvent);
//        });
//
//        Thread.sleep(300);
//
//        assertEquals(2, c.chatList.getItems().size());
//    }
//
//    @Test
//    void websocketShouldUpdateMsgOnUpdatedEvent() throws Exception {
//        ChatComponent c = createComponent();
//
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            c.init();
//            c.render();
//
//            c.groups.setAll(groups);
//
//            c.loadChat(group);
//
//            latch.countDown();
//        });
//
//        assertTrue(latch.await(2, TimeUnit.SECONDS));
//        Thread.sleep(300);
//
//        Message updatedMessage = new Message(
//                message1.createdAt(),
//                message1.updatedAt(),
//                message1._id(),
//                message1.sender(),
//                "Updated text"
//        );
//        Event<Message> messageEvent = new Event<>("groups.group1.messages." + message1._id() + ".updated", updatedMessage);
//        messageSubject.onNext(messageEvent);
//
//        Thread.sleep(300);
//
//        // check if the message was updated
//        assertTrue(c.messages.stream()
//                .anyMatch(m -> m._id().equals(message1._id()) && m.body().equals("Updated text")));
//    }
//
//    @Test
//    void websocketShouldRemoveMsgOnDeletedEvent() throws Exception {
//        ChatComponent c = createComponent();
//
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            c.init();
//            c.render();
//
//            c.groups.setAll(groups);
//
//            c.loadChat(group);
//
//            latch.countDown();
//        });
//
//        assertTrue(latch.await(2, TimeUnit.SECONDS));
//        Thread.sleep(300);
//
//        // simulate a delete event
//        Event<Message> deleteEvent = new Event<>("groups.group1.messages." + message1._id() + ".deleted", message1);
//        messageSubject.onNext(deleteEvent);
//
//        Thread.sleep(300);
//
//        // check if the message was removed
//        assertEquals(0, c.messages.size());
//        assertTrue(c.messages.stream().noneMatch(m -> m._id().equals(message1._id())));
//        assertEquals(0, c.chatList.getItems().size());
//    }
//
//}