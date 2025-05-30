package de.uniks.stp25.controller;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.component.OnlineUserComponent;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.Event;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import io.reactivex.rxjava3.subjects.Subject;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;


@ExtendWith(MockitoExtension.class)
class OnlineUserListTest {
    @Mock
    PioneersApiService pioneersApiService;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    EventListener eventListener;
    @Spy
    Subscriber subscriber;

    final Subject<Event<User>> subject = BehaviorSubject.create();

    @FXML
    ListView<User> onlineUsersList = new ListView<>();

    User user1 = new User("2025-01-01T00:00:00Z", "2025-01-01T01:00:00Z", "user1", "Alice", "online", "avatar1");
    User user2 = new User("2025-01-01T00:00:00Z", "2025-01-01T01:00:00Z", "user2", "Bob", "online", "avatar2");
    User userOffline = new User("2025-01-01T00:00:00Z", "2025-01-01T01:00:00Z", "user3", "Eve", "offline", "avatar3");

    @BeforeAll
    public static void initJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {}
    }

    @BeforeEach
    void setup() {
        Mockito.when(tokenStorage.getAccessToken()).thenReturn("token");
        Response<List<User>> response = Response.success(List.of(user1, user2, userOffline));
        Mockito.when(pioneersApiService.getUsers("token")).thenReturn(Observable.just(response));
        Mockito.doReturn(subject).when(eventListener).listen("users.*.*", User.class);
    }

    private OnlineUserComponent createComponent() {
        OnlineUserComponent c = new OnlineUserComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.onlineUsersList = onlineUsersList;

        return c;
    }

    @Test
    void renderShouldLoadOnlyOnlineUsers() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        OnlineUserComponent c = createComponent();
        c.init();
        c.render();
        Platform.runLater(() -> {
            try {
                assertEquals(2, c.onlineUsersList.getItems().size());
                assertTrue(c.onlineUsersList.getItems().containsAll(List.of(user1, user2)));
                assertFalse(c.onlineUsersList.getItems().contains(userOffline));
            } finally {
                latch.countDown();
            }

        });

    }

    @Test
    void websocketShouldAddUserOnCreatedEvent() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        OnlineUserComponent c = createComponent();
        c.init();
        c.render();

        User newUser = new User("2024-01-04", "2024-05-04", "user4", "Charlie", "online", "avatar4.png");
        int oldSize = c.onlineUsersList.getItems().size();
        subject.onNext(new Event<>("users.4.created", newUser));

        Platform.runLater(() -> {
            try {
                assertEquals(oldSize + 1, c.onlineUsersList.getItems().size());
                assertTrue(c.onlineUsersList.getItems().contains(newUser));
            } finally {
                latch.countDown();
            }
            try {
                assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

    }

    @Test
    void websocketShouldUpdateUserAndFilterOffline() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        OnlineUserComponent c = createComponent();
        c.init();

        User updatedUser = new User(user2.createdAt(), user2.updatedAt(), user2._id(), user2.name(), "offline", user2.avatar());
        subject.onNext(new Event<>("users.2.updated", updatedUser));

        Platform.runLater(() -> {
            try {
                assertFalse(c.onlineUsersList.getItems().stream()
                        .anyMatch(u -> u._id().equals(user2._id())));
            } finally {
                latch.countDown();
            }

        });
        assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");

    }

    @Test
    void websocketShouldUpdateUserAndKeepOnline() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        OnlineUserComponent c = createComponent();
        c.init();
        User updatedUser = new User(user2.createdAt(), user2.updatedAt(), user2._id(), "Bobby", "online", user2.avatar());
        subject.onNext(new Event<>("users.2.updated", updatedUser));
        c.render();
        Platform.runLater(() -> {
            try {
                assertTrue(c.onlineUsersList.getItems().stream()
                        .anyMatch(u -> u._id().equals(user2._id()) && u.name().equals("Bobby")));
            } finally {
                latch.countDown();
            }
            try {
                assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

    }

    @Test
    void websocketShouldRemoveUserOnDeletedEvent() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        OnlineUserComponent c = createComponent();
        c.init();
        c.render();
        int oldSize = c.onlineUsersList.getItems().size();


        subject.onNext(new Event<>("users.1.deleted", user1));

        Platform.runLater(() -> {
            try {
                assertEquals(oldSize - 1, c.onlineUsersList.getItems().size());
                assertFalse(c.onlineUsersList.getItems().contains(user1));
            } finally {
                latch.countDown();
            }
            try {
                assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

    }
}
}
