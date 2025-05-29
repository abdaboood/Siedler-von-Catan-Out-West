package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.Group;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.component.ChatComponent;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.Event;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import io.reactivex.rxjava3.subjects.Subject;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class ChatTest {
    @Mock
    PioneersApiService pioneersApiService;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    EventListener eventListener;
    @Spy
    Subscriber subscriber;

    final Subject<Event<Group>> groupSubject = BehaviorSubject.create();
    final Subject<Event<Message>> messageSubject = BehaviorSubject.create();


    @FXML
    ListView<Message> chatList = new ListView<>();

    Message message1 = new Message("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "user1", "group1", "Hello");
    Message message2 = new Message("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "user1", "group1", "Hello again");
    User otherUser = new User("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "user2", "Nima", "online", "avatar1.png");
    User currentUser = new User("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "user1", "Haneen", "online", "avatar2.png");
    Group group = new Group("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "group1", otherUser.name(), List.of(currentUser.name(), otherUser.name()));
    Group currentChat = new Group("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "group1", otherUser.name(), List.of(currentUser.name(), otherUser.name()));

    List<Group> groups = List.of(group);
    List<Message> messages = List.of(message1, message2);

    @BeforeAll
    public static void initJfxToolkit() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
        }
    }

    @BeforeEach
    void setup() {
        Mockito.lenient().when(tokenStorage.getAccessToken()).thenReturn("token");

        List<Group> chat = List.of(group);
        Mockito.lenient().when(pioneersApiService.getGroupsWithMember(otherUser._id()))
                .thenReturn(Observable.just(chat));

        Mockito.doReturn(groupSubject).when(eventListener).listen("groups.*.*", Group.class);
        Mockito.lenient().doReturn(messageSubject).when(eventListener).listen("groups.group1.messages.*.*", Message.class);
    }

    @Test
    void testChatInitialization() {
        ChatComponent c = new ChatComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.chatList = chatList;

        // Manually initialize FXML components
        c.messageField = new TextField("Hello");
        c.sendMessageButton = new Button();
        c.sendMessageButton.setDisable(false);
        c.loadingIndicator = new ProgressIndicator();

        c.init();

        Platform.runLater(() -> c.handlePrivateChat(otherUser));

        Platform.runLater(() -> {
            assertEquals(0, c.groups.size());
            assertTrue(c.groups.containsAll(groups));
            assertEquals(currentChat, c.currentChatGroup);
        });

        c.render();

        Platform.runLater(() ->
                assertEquals(2, c.chatList.getItems().size())
        );
    }

    @Test
    void websocketShouldAddNewMsgOnCreatedEvent() {
        ChatComponent c = new ChatComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.chatList = chatList;

        // Manually initialize FXML components
        c.messageField = new TextField("Hello");
        c.sendMessageButton = new Button();
        c.sendMessageButton.setDisable(false);
        c.loadingIndicator = new ProgressIndicator();

        c.init();

        Message newMessage = new Message(
                "2025-04-20T10:00:00Z",
                "2025-05-20T10:05:00Z", "123",
                "user1",
                "New message in group 2");
        Event<Message> messageEvent = new Event<>("groups.group1.messages.*.created", newMessage);

        messageSubject.onNext(messageEvent);

        c.render();

        Platform.runLater(() ->
                assertEquals(3, c.chatList.getItems().size())
        );
    }

    @Test
    void websocketShouldUpdateMsgOnUpdatedEvent() {
        ChatComponent c = new ChatComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.chatList = chatList;

        // Manually initialize FXML components
        c.messageField = new TextField("Hello");
        c.sendMessageButton = new Button();
        c.sendMessageButton.setDisable(false);
        c.loadingIndicator = new ProgressIndicator();

        c.init();

        c.render();
        Platform.runLater(() ->
                assertEquals(3, c.chatList.getItems().size())
        );

        Platform.runLater(() -> assertTrue(c.messages.stream().anyMatch(m ->
                m._id().equals(message1._id()) && Objects.equals(m.body(), message1.body())
        )));


        Message updatedMessage = new Message(
                message1.createdAt(),
                message1.updatedAt(),
                message1._id(),
                message1.sender(),
                "Updated message in group 1"
        );
        Event<Message> messageEvent = new Event<>(
                "groups.group1.messages." + message1._id() + ".updated",
                updatedMessage);

        messageSubject.onNext(messageEvent);

        // Assertion: message body should now be updated
        Platform.runLater(() -> assertTrue(c.messages.stream().anyMatch(m ->
                m._id().equals(message1._id()) && Objects.equals(m.body(), "Updated message in group 1")
        )));
    }

    @Test
    void websocketShouldRemoveMsgOnDeletedEvent() {
        ChatComponent c = new ChatComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.chatList = chatList;

        // Manually initialize FXML components
        c.messageField = new TextField("Hello");
        c.sendMessageButton = new Button();
        c.sendMessageButton.setDisable(false);
        c.loadingIndicator = new ProgressIndicator();

        c.init();

        c.render();
        Platform.runLater(() ->
                assertEquals(3, c.chatList.getItems().size())
        );

        Message deletedMessage = new Message(
                message1.createdAt(),
                message1.updatedAt(),
                message1._id(),
                message1.sender(),
                "Deleted message in group 1"
        );
        Event<Message> messageEvent = new Event<>(
                "groups.group1.messages." + message1._id() + ".deleted",
                deletedMessage);

        messageSubject.onNext(messageEvent);

        // Assertion: message should be removed
        Platform.runLater(() -> assertTrue(c.messages.stream().noneMatch(m ->
                m._id().equals(message1._id())
        )));

        Platform.runLater(() -> assertEquals(2, c.chatList.getItems().size()));
    }
}
