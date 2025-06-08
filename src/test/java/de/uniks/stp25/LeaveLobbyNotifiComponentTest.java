package de.uniks.stp25;

import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.component.GameRoomComponent;
import de.uniks.stp25.component.LeaveLobbyNotifComponent;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LeaveLobbyNotifiComponentTest {
    @Mock
    PioneersApiService pioneersApiService;
    @Mock
    GameMembersApi gameMembersApi;
    @Mock
    TokenStorage tokenStorage;

    GameRoomComponent gameRoomComponent = new GameRoomComponent();
    GameRoomComponent gameRoomComponent2 = new GameRoomComponent();
    GameDto gameDto = new GameDto(null, null, "gameId", "game", "user1", 2);
    LeaveLobbyNotifComponent leaveLobbyNotifCom = new LeaveLobbyNotifComponent();
    Member firstMember = new Member(null, null, "gamId", "user2", true);
    Response<Member> mockResponse = Response.success(firstMember);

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
    void setUp() {
        lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
        lenient().when(tokenStorage.getUserId()).thenReturn("user2");
        lenient().when(gameMembersApi.deleteMember(anyString(), anyString())).thenReturn(Observable.just(mockResponse));

        //insert mocks
        leaveLobbyNotifCom.pioneersApiService = this.pioneersApiService;
        leaveLobbyNotifCom.tokenStorage = this.tokenStorage;
        leaveLobbyNotifCom.gameDto = this.gameDto;
        leaveLobbyNotifCom.gameMembersApi = this.gameMembersApi;

        //initialise fxml components
        leaveLobbyNotifCom.rootPane = new StackPane();
        leaveLobbyNotifCom.container = new StackPane();
        leaveLobbyNotifCom.lobbyBox = new VBox();

        leaveLobbyNotifCom.container.getChildren().add(leaveLobbyNotifCom);
        leaveLobbyNotifCom.container.getChildren().add(gameRoomComponent2);
        leaveLobbyNotifCom.container.getChildren().add(gameRoomComponent);
        leaveLobbyNotifCom.rootPane.getChildren().add(leaveLobbyNotifCom);
    }

    @Test
    void returnToLobbyTest() {
        //check if the scene gets changed
        assertTrue(leaveLobbyNotifCom.rootPane.getChildren().contains(leaveLobbyNotifCom));
        leaveLobbyNotifCom.returnToLobby();
        assertFalse(leaveLobbyNotifCom.rootPane.getChildren().contains(leaveLobbyNotifCom));

    }

    @Test
    void leaveLobbyTest() {
        //check if the scene gets changed
        assertTrue(leaveLobbyNotifCom.rootPane.getChildren().contains(leaveLobbyNotifCom));
        assertTrue(leaveLobbyNotifCom.container.getChildren().contains(gameRoomComponent));

        leaveLobbyNotifCom.leaveLobby();

        assertFalse(leaveLobbyNotifCom.rootPane.getChildren().contains(leaveLobbyNotifCom));
        assertFalse(leaveLobbyNotifCom.container.getChildren().contains(gameRoomComponent));

        //check if the member is deleted from the lobby
        verify(gameMembersApi, timeout(1)).deleteMember(anyString(), anyString());


    }
}
