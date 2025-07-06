//package de.uniks.stp25;
//
//import de.uniks.stp25.api.GameMembersApi;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import de.uniks.stp25.api.dto.Member;
//import de.uniks.stp25.component.GroupMemberList;
//import de.uniks.stp25.component.JoinGameComponent;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.core.Observable;
//import javafx.application.Platform;
//import javafx.scene.control.PasswordField;
//import javafx.scene.layout.StackPane;
//import javafx.scene.layout.VBox;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import retrofit2.Response;
//
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicReference;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.lenient;
//
//@ExtendWith(MockitoExtension.class)
//public class JoinComponentTest {
//    @Mock
//    GameMembersApi gameMembersApi;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    GroupMemberList groupMemberList;
//
//    //todo hier fuer api v3 gamesettingsDto/boolean values hinzugefuegt ,immer false
//    GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//    boolean dummyBoolean = false;
//
//    JoinGameComponent joinGameComponent = new JoinGameComponent();
//    GameDto game = new GameDto(null, null, "gameId", "Game", "User", 21, false, dummySettings);
//    Member newMember = new Member(null, null, "123", "User", false, null,dummyBoolean);
//    Response<Member> mockResponse = Response.success(newMember);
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
//    void setup() {
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
//
//        lenient().when(gameMembersApi.joinGame(game._id(), "password", "null")).thenReturn(Observable.just(mockResponse));
//
//        //insert mocks
//        joinGameComponent.gameMembersApi = this.gameMembersApi;
//        joinGameComponent.gameDto = this.game;
//        joinGameComponent.groupMemberList = this.groupMemberList;
//        //initialise fxml components
//        joinGameComponent.lobbyPasswordField = new PasswordField();
//        joinGameComponent.lobbyPasswordField.setText("password");
//
//        joinGameComponent.container = new StackPane();
//        joinGameComponent.rootPane = new StackPane();
//        joinGameComponent.gameBox = new VBox();
//        joinGameComponent.rootPane.getChildren().add(joinGameComponent);
//
//    }
//
//    @Test
//    void joinGameTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        joinGameComponent.joinGame();
//        gameMembersApi.joinGame(game._id(), "password", "null");
//
//        Platform.runLater(() -> {
//            try {
//                assertFalse(joinGameComponent.rootPane.getChildren().contains(joinGameComponent));
//
//            } catch (Throwable t) {
//                error.set(t);
//            } finally {
//                latch.countDown();
//            }
//        });
//
//        try {
//            assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//    }
//
//    @Test
//    void returnToGameListTest() {
//        //check if the scene gets changed
//        assertTrue(joinGameComponent.rootPane.getChildren().contains(joinGameComponent));
//        joinGameComponent.returnToGameList();
//        assertFalse(joinGameComponent.rootPane.getChildren().contains(joinGameComponent));
//    }
//}
