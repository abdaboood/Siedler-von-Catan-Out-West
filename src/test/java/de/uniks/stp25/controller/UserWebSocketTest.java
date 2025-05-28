package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UpdateUserDto;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.Event;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import retrofit2.Response;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UserWebSocketTest {
/*
    MainScreenController controller;

    @Mock
    Subscriber subscriber;

    @Mock
    EventListener eventListener;

    @Mock
    TokenStorage tokenStorage;

    @Mock
    App app;

    @Mock
    PioneersApiService pioneersApiService;

    ObservableList<User> userList;

    @BeforeAll
    static void initToolkit() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await();
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        userList = FXCollections.observableArrayList();

        controller = new MainScreenController();

        // Dummy-DTO
        UpdateUserDto updateUser = new UpdateUserDto("testUser","1","pw2");
        List<UpdateUserDto> dtoList = List.of(updateUser);

        Response<List<UpdateUserDto>> response = Response.success(dtoList);

        // Mocks konfigurieren
        when(tokenStorage.getAccessToken()).thenReturn("mock-token");
        when(pioneersApiService.getUsers(anyString()))
                .thenReturn(Observable.just(response));

        // Injektion
        controller.pioneersApiService = pioneersApiService;
        controller.tokenStorage = tokenStorage;
        controller.app = app;
        controller.eventListener = eventListener;
        controller.subscriber = subscriber;

        controller.onlineUsersList = new ListView<>();
        controller.onlineUsersList.setItems(FXCollections.observableArrayList());
    }

    //@Test
    void testUserCreatedEvent() {
        User user = new User().setId("1").setName("Alice");
        Event<User> event = new Event<>("users.1.created", user);

        Observable<Event<User>> observable = Observable.just(event);

        doAnswer(invocation -> {
            Consumer<Event<User>> callback = invocation.getArgument(1);
            callback.accept(event);
            return null;
        }).when(subscriber).subscribe(eq(observable), any());

        when(eventListener.listen(eq("users.*.*"), eq(User.class))).thenReturn(Observable.just(event));

        controller.render();

        Platform.runLater(() -> {
            assertEquals(1, userList.size());
            assertEquals("Alice", userList.get(0).getName());
        });
    }

    //@Test
    void testUserUpdatedEvent() {
        User existing = new User().setId("1").setName("OldName");
        userList.add(existing);

        User updated = new User().setId("1").setName("NewName");
        Event<User> event = new Event<>("users.1.updated", updated);

        Observable<Event<User>> observable = Observable.just(event);

        doAnswer(invocation -> {
            Consumer<Event<User>> callback = invocation.getArgument(1);
            callback.accept(event);
            return null;
        }).when(subscriber).subscribe(eq(observable), any());

        when(eventListener.listen(eq("users.*.*"), eq(User.class))).thenReturn(Observable.just(event));

        controller.render();

        Platform.runLater(() -> {
            assertEquals("NewName", userList.get(0).getName());
        });
    }

    //@Test
    void testUserDeletedEvent() {
        User existing = new User().setId("1").setName("ToDelete");
        userList.add(existing);

        Event<User> event = new Event<>("users.1.deleted", existing);

        Observable<Event<User>> observable = Observable.just(event);

        doAnswer(invocation -> {
            Consumer<Event<User>> callback = invocation.getArgument(1);
            callback.accept(event);
            return null;
        }).when(subscriber).subscribe(eq(observable), any());

        when(eventListener.listen(eq("users.*.*"), eq(User.class))).thenReturn(Observable.just(event));

        controller.render();

        Platform.runLater(() -> {
            assertTrue(userList.isEmpty());
        });
    }*/
}
