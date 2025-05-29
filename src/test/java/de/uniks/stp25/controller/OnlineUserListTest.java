package de.uniks.stp25.controller;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UserNewDto;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.LogoutComponent;
import de.uniks.stp25.component.MainScreenSettingsComponent;
import de.uniks.stp25.component.OnlineUserComponent;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.Event;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import io.reactivex.rxjava3.subjects.Subject;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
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

    final Subject<Event<UserNewDto>> subject = BehaviorSubject.create();

    @FXML
    ListView<UserNewDto> onlineUsersList = new ListView<>();

    UserNewDto user1 = new UserNewDto("2025-01-01T00:00:00Z", "2025-01-01T01:00:00Z", "user1", "Alice", "online", "avatar1");
    UserNewDto user2 = new UserNewDto("2025-01-01T00:00:00Z", "2025-01-01T01:00:00Z", "user2", "Bob", "online", "avatar2");
    UserNewDto userOffline = new UserNewDto("2025-01-01T00:00:00Z", "2025-01-01T01:00:00Z", "user3", "Eve", "offline", "avatar3");


    @BeforeAll
    public static void initJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {}
    }

    @BeforeEach
    void setup() {
        Mockito.when(tokenStorage.getAccessToken()).thenReturn("token");

        Response<List<UserNewDto>> response = Response.success(List.of(user1, user2, userOffline));
        Mockito.when(pioneersApiService.getUsers("token"))
                .thenReturn(Observable.just(response));
        Mockito.doReturn(subject).when(eventListener).listen("users.*.*", UserNewDto.class);
    }


    @Test
    void renderShouldLoadOnlyOnlineUsers() {
        OnlineUserComponent c= new OnlineUserComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.onlineUsersList = onlineUsersList;
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {}

        c.init();
        c.render();

        assertEquals(2, c.onlineUsersList.getItems().size());
        assertTrue(c.onlineUsersList.getItems().containsAll(List.of(user1, user2)));
        assertFalse(c.onlineUsersList.getItems().contains(userOffline));
    }

    @Test
    void websocketShouldAddUserOnCreatedEvent() {
        OnlineUserComponent c= new OnlineUserComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.onlineUsersList = onlineUsersList;

        c.init();
        c.render();

        int oldSize = c.onlineUsersList.getItems().size();

        UserNewDto newUser = new UserNewDto("2024-01-04", "2024-05-04", "user4", "Charlie", "online", "avatar4.png");
        subject.onNext(new Event<>("users.4.created", newUser));

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {}


        assertEquals(oldSize + 1, c.onlineUsersList.getItems().size());
        assertTrue(c.onlineUsersList.getItems().contains(newUser));
    }

    @Test
    void websocketShouldUpdateUserAndFilterOffline() {
        OnlineUserComponent c= new OnlineUserComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.onlineUsersList = onlineUsersList;
        c.init();
        c.render();

        // Simuliere, dass Bob offline geht
        UserNewDto updatedUser = new UserNewDto(user2.createdAt(), user2.updatedAt(), user2._id(), user2.name(), "offline", user2.avatar());
        subject.onNext(new Event<>("users.2.updated", updatedUser));

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {}

        // Bob muss entfernt worden sein
        assertFalse(c.onlineUsersList.getItems().stream()
                .anyMatch(u -> u._id().equals(user2._id())));
    }

    @Test
    void websocketShouldUpdateUserAndKeepOnline() {
        OnlineUserComponent c= new OnlineUserComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.onlineUsersList = onlineUsersList;
        c.init();
        c.render();
        // Bob ändert seinen Namen, bleibt aber online
        UserNewDto updatedUser = new UserNewDto(user2.createdAt(), user2.updatedAt(), user2._id(), "Bobby", "online", user2.avatar());
        subject.onNext(new Event<>("users.2.updated", updatedUser));

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {}

        assertTrue(c.onlineUsersList.getItems().stream()
                .anyMatch(u -> u._id().equals(user2._id()) && u.name().equals("Bobby")));
    }

    @Test
    void websocketShouldRemoveUserOnDeletedEvent() {
        OnlineUserComponent c= new OnlineUserComponent();
        c.tokenStorage = tokenStorage;
        c.pioneersApiService = pioneersApiService;
        c.eventListener = eventListener;
        c.subscriber = subscriber;
        c.onlineUsersList = onlineUsersList;

        c.init();
        c.render();
        int oldSize = c.onlineUsersList.getItems().size();



        subject.onNext(new Event<>("users.1.deleted", user1));

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {}

        assertEquals(oldSize - 1, c.onlineUsersList.getItems().size());
        assertFalse(c.onlineUsersList.getItems().contains(user1));
    }
}
