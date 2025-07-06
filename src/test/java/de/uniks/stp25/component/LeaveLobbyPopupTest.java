//package de.uniks.stp25.component;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.api.GameMembersApi;
//import de.uniks.stp25.api.GamesApi;
//import de.uniks.stp25.api.UsersApi;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import de.uniks.stp25.api.dto.Member;
//import de.uniks.stp25.api.dto.User;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.core.Observable;
//import javafx.application.Platform;
//import javafx.embed.swing.JFXPanel;
//import javafx.scene.control.Button;
//import javafx.scene.control.ComboBox;
//import javafx.scene.effect.BoxBlur;
//import javafx.scene.layout.Pane;
//import javafx.scene.layout.StackPane;
//import javafx.scene.layout.VBox;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//import retrofit2.Response;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertNull;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//public class LeaveLobbyPopupTest {
//
//    private static boolean fxStarted = false;
//    @Mock
//    LeaveLobbyPopupComponent component;
//    @Mock
//    GamesApi gamesApi;
//    @Mock
//    GameMembersApi gameMembersApi;
//    @Mock
//    UsersApi usersApi;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    App app;
//
//    @BeforeAll
//    static void initToolkit() {
//        if (!fxStarted) {
//            new JFXPanel(); // Initializes JavaFX
//            Platform.setImplicitExit(false);
//            fxStarted = true;
//        }
//    }
//
//    @BeforeEach
//    public void setup() {
//        gamesApi = mock(GamesApi.class);
//        gameMembersApi = mock(GameMembersApi.class);
//        usersApi = mock(UsersApi.class);
//        tokenStorage = mock(TokenStorage.class);
//        app = mock(App.class);
//
//        component = new LeaveLobbyPopupComponent();
//        component.app = app;
//        component.apiService = gamesApi;
//        component.gameMembersApi = gameMembersApi;
//        component.usersApi = usersApi;
//        component.tokenStorage = tokenStorage;
//
//        component.memberComboBox = new ComboBox<>();
//        component.memberSection = new VBox();
//        component.memberConfirmSection = new VBox();
//        component.leaveAsHostButton = new Button();
//        component.deleteGameButton = new Button();
//    }
//
//    @Test
//    public void testHostTransfersHostAndLeaves() {
//        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//        GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//        boolean dummyBoolean = false;
//        when(tokenStorage.getUserId()).thenReturn("host123");
//        GameDto game = new GameDto("created", "updated", "gameId123", "Test Game", "host123", 1,dummyBoolean, dummySettings);
//        Member otherMember = new Member("created", "updated", "gameId123", "user456", false, "e0e0e0",dummyBoolean);
//
//        when(gamesApi.getGame("gameId123"))
//                .thenReturn(Observable.just(Response.success(game)));
//
//        when(gameMembersApi.getMembers("gameId123"))
//                .thenReturn(Observable.just(Response.success(List.of(otherMember))));
//
//        when(usersApi.getUsers(any()))
//                .thenReturn(Observable.just(Response.success(List.of(new User("c", "u", "user456", "TestUser", "", "")))));
//
//        when(gamesApi.patchGame(eq("gameId123"), eq("user456"), any(), any(), anyBoolean(), any()))
//                .thenReturn(Observable.just(Response.success(game)));
//
//        when(gameMembersApi.deleteMember("gameId123", "host123"))
//                .thenReturn(Observable.just(Response.success(null)));
//
//        Platform.runLater(() -> {
//            component.setGameDto(game);
//            component.memberComboBox.getItems().add(otherMember);
//            component.memberComboBox.setValue(otherMember);
//            component.onLeaveAsHostClicked();
//        });
//
//        verify(gamesApi, timeout(1000)).patchGame(eq("gameId123"), eq("user456"), any(), any(), anyBoolean(), any());
//        verify(gameMembersApi, timeout(1000)).deleteMember("gameId123", "host123");
//    }
//
//    @Test
//    public void testHostDeletesGame() {
//        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//        GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//        when(tokenStorage.getUserId()).thenReturn("host123");
//        GameDto game = new GameDto("created", "updated", "gameId123", "Test Game", "host123", 1, false,dummySettings);
//
//        when(gamesApi.deleteGame("gameId123"))
//                .thenReturn(Observable.just(Response.success(game)));
//
//        component.currentGameId = "gameId123";
//        Platform.runLater(component::onDeleteGameClicked);
//
//        verify(gamesApi, timeout(1000)).deleteGame("gameId123");
//    }
//
//    @Test
//    public void testMemberLeavesGame() {
//        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//        GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//        when(tokenStorage.getUserId()).thenReturn("user456");
//        GameDto game = new GameDto("created", "updated", "gameId123", "Test Game", "host123", 1, false,dummySettings);
//
//        when(gameMembersApi.deleteMember("gameId123", "user456"))
//                .thenReturn(Observable.just(Response.success(null)));
//
//        component.currentGameId = "gameId123";
//        component.currentUserId = "user456";
//        component.memberSection.setVisible(false);
//
//        Platform.runLater(component::onLeaveAsMemberClicked);
//
//        verify(gameMembersApi, timeout(1000)).deleteMember("gameId123", "user456");
//    }
//
//    @Test
//    public void testOnCloseClicked() {
//        Pane parent = new StackPane();
//        parent.getChildren().add(component);
//
//        VBox dummyBox = new VBox();
//        dummyBox.setDisable(true);
//        dummyBox.setEffect(new BoxBlur());
//
//        component.mainBox = dummyBox;
//
//        Platform.runLater(() -> {
//            if (!parent.getChildren().contains(component)) {
//                parent.getChildren().add(component);
//            }
//            component.onCloseClicked();
//
//            assertFalse(dummyBox.isDisable());
//            assertNull(dummyBox.getEffect());
//            assertFalse(parent.getChildren().contains(component));
//        });
//    }
//}
