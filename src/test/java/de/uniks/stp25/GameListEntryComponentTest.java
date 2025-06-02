package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.component.GameListEntryComponent;
import de.uniks.stp25.component.JoinGameComponent;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GameListEntryComponentTest {
    @Mock
    PioneersApiService pioneersApiService;
    @Mock
    TokenStorage tokenStorage;

    GameListEntryComponent gameListEntryComponent = new GameListEntryComponent();
    JoinGameComponent joinGameComponent = new JoinGameComponent();
    GameDto gameDto = new GameDto(null, null, "gameId", "game", "user1", 2);
    User user = new User(null, null,"user1","user1", "online", "password");
    Response<User> response = Response.success(user);

    @BeforeAll
    public static void initJfxToolkit() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    @BeforeEach
    void setup() {
        lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
        lenient().when(tokenStorage.getUserId()).thenReturn("user1");
        lenient().when(pioneersApiService.getUser(anyString(), anyString())).thenReturn(Observable.just(response));

        //insert mocks
        gameListEntryComponent.pioneersApiService = this.pioneersApiService;
        gameListEntryComponent.tokenStorage = this.tokenStorage;

        gameListEntryComponent.joinGameCom = this.joinGameComponent;

        //initialise fxml components
        gameListEntryComponent.lobbyNameLabel = new Label();
        gameListEntryComponent.hostLabel = new Label();
        gameListEntryComponent.playersCountLabel = new Label();
        gameListEntryComponent.rootPane = new StackPane();
        gameListEntryComponent.gameBox = new VBox();
        gameListEntryComponent.container = new StackPane();

    }

    @Test
    void setItemTest() {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        gameListEntryComponent.setItem(gameDto);

        verify(pioneersApiService, times(1)).getUser(anyString(), anyString());

        //check if the labels for host, lobbyname and members are initialised correctly
        Platform.runLater(() -> {
            try {
                assertEquals("user1", gameListEntryComponent.hostLabel.getText());
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });

        assertEquals(this.gameDto.name(), gameListEntryComponent.lobbyNameLabel.getText());
        assertEquals(String.valueOf(this.gameDto.members()), gameListEntryComponent.playersCountLabel.getText());

        try {
            assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (error.get() != null) {
            fail(error.get());
        }

    }

    @Test
    void joinGameTest() {
        assertNull(gameListEntryComponent.joinGameCom.rootPane);
        assertNull(gameListEntryComponent.joinGameCom.gameBox);
        assertNull(gameListEntryComponent.joinGameCom.container);
        assertNull(gameListEntryComponent.joinGameCom.gameDto);

        assertFalse(gameListEntryComponent.gameBox.isDisabled());
        assertNull(gameListEntryComponent.gameBox.getEffect());
        assertFalse(gameListEntryComponent.rootPane.getChildren().contains(gameListEntryComponent.joinGameCom));

        gameListEntryComponent.joinGame();

        assertEquals(gameListEntryComponent.rootPane, gameListEntryComponent.joinGameCom.rootPane);
        assertEquals(gameListEntryComponent.gameBox, gameListEntryComponent.joinGameCom.gameBox);
        assertEquals(gameListEntryComponent.container, gameListEntryComponent.joinGameCom.container);

        //check if scene is changed
        assertTrue(gameListEntryComponent.gameBox.isDisabled());
        assertNotNull(gameListEntryComponent.gameBox.getEffect());
        assertTrue(gameListEntryComponent.rootPane.getChildren().contains(gameListEntryComponent.joinGameCom));
    }

}
