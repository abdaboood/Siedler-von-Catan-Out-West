package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.component.GameRoomComponent;
import de.uniks.stp25.component.JoinGameComponent;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxToolkit;
import retrofit2.Response;

import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JoinComponentTest {
    @Mock
    PioneersApiService pioneersApiService;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    GameRoomComponent gameRoomComponent;

    JoinGameComponent joinGameComponent = new JoinGameComponent();
    GameDto game = new GameDto(null, null, "gameId", "Game", "User", 21);
    Member newMember = new Member(null, null, "123", "User", false);
    Response<Member> mockResponse = Response.success(newMember);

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

        lenient().when(pioneersApiService.joinGame(game._id(), "password"))
                .thenReturn(Observable.just(mockResponse));

        //insert mocks
        joinGameComponent.pioneersApiService = this.pioneersApiService;
        joinGameComponent.gameDto = this.game;
        joinGameComponent.gameRoomCom = this.gameRoomComponent;
        //initialise fxml components
        joinGameComponent.lobbyPasswordField = new PasswordField();
        joinGameComponent.lobbyPasswordField.setText("password");

        joinGameComponent.container = new StackPane();
        joinGameComponent.rootPane = new StackPane();
        joinGameComponent.gameBox = new VBox();
        joinGameComponent.rootPane.getChildren().add(joinGameComponent);

    }

    @Test
    void joinGameTest() {
        joinGameComponent.joinGame();
        verify(pioneersApiService, times(1)).joinGame(game._id(), "password");

        try {
            FxToolkit.setupFixture(() -> {
                assertFalse(joinGameComponent.rootPane.getChildren().contains(joinGameComponent));
                //check if there is a scene change to GameRoomScreen
                assertTrue(joinGameComponent.container.getChildren().contains(gameRoomComponent));
            });
        } catch (TimeoutException e) {
            throw new RuntimeException(e);
        }

    }
}
