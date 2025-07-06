//package de.uniks.stp25;
//
//import de.uniks.stp25.api.GameMembersApi;
//import de.uniks.stp25.api.GamesApi;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import de.uniks.stp25.api.dto.Member;
//import de.uniks.stp25.component.GameListCreateGameComponent;
//import de.uniks.stp25.component.GroupMemberList;
//import de.uniks.stp25.service.GameService;
//import io.reactivex.rxjava3.core.Observable;
//import javafx.application.Platform;
//import javafx.scene.control.CheckBox;
//import javafx.scene.control.PasswordField;
//import javafx.scene.control.TextField;
//import javafx.scene.effect.BoxBlur;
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
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyBoolean;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//
//@ExtendWith(MockitoExtension.class)
//public class GameListCreateGameComponentTest {
//    @Mock
//    GameMembersApi gameMembersApi;
//    @Mock
//    GameService gameService;
//    @Mock
//    GamesApi gamesApi;
//
//
//    //todo hier fuer api v3 gamesettingsDto/boolean values hinzugefuegt ,immer false
//    GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//    boolean dummyBoolean = false;
//
//
//    GameListCreateGameComponent gameListCreateGameComponent = new GameListCreateGameComponent();
//    GroupMemberList groupMemberList = new GroupMemberList();
//    GameDto gameDto = new GameDto(null, null, "gameId", "game", "user1", 2, false, dummySettings);
//    Member firstMember = new Member(null, null, "gamId", "user1", true, "e0e0e0", dummyBoolean);
//
//
//    Response<GameDto> response = Response.success(gameDto);
//    Response<Member> response2 = Response.success(firstMember);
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
//        lenient().when(gameService.isValid(anyString(), anyString())).thenReturn(true);
//        //String name = anyString();
//        //String password = anyString();
//        lenient().when(gamesApi.createGame(anyString(), anyString(), any(), anyBoolean())).thenReturn(Observable.just(response));
//        lenient().when(gameMembersApi.patchMember(anyString(), anyString(), anyBoolean(),anyString())).thenReturn(Observable.just(response2));
//        //insert mocks
//        gameListCreateGameComponent.gameMembersApi = this.gameMembersApi;
//        gameListCreateGameComponent.gameService = this.gameService;
//        gameListCreateGameComponent.groupMemberList = this.groupMemberList;
//        gameListCreateGameComponent.gamesApi = this.gamesApi;
//
//
//        //initialise fxml components
//        gameListCreateGameComponent.showPasswordCheckBox = new CheckBox();
//        gameListCreateGameComponent.visiblePasswordField = new TextField();
//        gameListCreateGameComponent.passwordField = new PasswordField();
//        gameListCreateGameComponent.gameNameField = new TextField();
//
//        gameListCreateGameComponent.gameBox = new VBox();
//        gameListCreateGameComponent.rootPane = new StackPane();
//        gameListCreateGameComponent.container = new StackPane();
//
//        gameListCreateGameComponent.rootPane.getChildren().add(gameListCreateGameComponent);
//        gameListCreateGameComponent.gameBox.setDisable(true);
//        gameListCreateGameComponent.gameBox.setEffect(new BoxBlur());
//        gameListCreateGameComponent.showPasswordCheckBox.setSelected(true);
//
//        gameListCreateGameComponent.visiblePasswordField.setVisible(false);
//        gameListCreateGameComponent.passwordField.setVisible(true);
//        gameListCreateGameComponent.visiblePasswordField.setManaged(false);
//        gameListCreateGameComponent.passwordField.setManaged(true);
//    }
//
//    @Test
//    void returnToGameListTest() {
//        assertTrue(gameListCreateGameComponent.gameBox.isDisable());
//        assertNotNull(gameListCreateGameComponent.gameBox.getEffect());
//        assertTrue(gameListCreateGameComponent.rootPane.getChildren().contains(gameListCreateGameComponent));
//
//        gameListCreateGameComponent.returnToGameList();
//
//        assertFalse(gameListCreateGameComponent.isDisable());
//        assertNull(gameListCreateGameComponent.gameBox.getEffect());
//        assertFalse(gameListCreateGameComponent.rootPane.getChildren().contains(gameListCreateGameComponent));
//    }
//
//    @Test
//    void createGameTest() {
//        gameListCreateGameComponent.createGame();
//
//        verify(gameService, times(1)).isValid(anyString(), anyString());
//        verify(gamesApi, times(1)).createGame(anyString(), anyString(), any(), anyBoolean());
//        //String name = anyString();
//        //String password = anyString();
//        //gamesApi.createGame(anyString(), anyString(), any(), anyBoolean());
//    }
//
//    @Test
//    void showPasswordTest() {
//        assertFalse(gameListCreateGameComponent.visiblePasswordField.isVisible());
//        assertFalse(gameListCreateGameComponent.visiblePasswordField.isManaged());
//        assertTrue(gameListCreateGameComponent.passwordField.isVisible());
//        assertTrue(gameListCreateGameComponent.passwordField.isManaged());
//
//        gameListCreateGameComponent.showPassword();
//
//        assertTrue(gameListCreateGameComponent.visiblePasswordField.isVisible());
//        assertTrue(gameListCreateGameComponent.visiblePasswordField.isManaged());
//        assertFalse(gameListCreateGameComponent.passwordField.isVisible());
//        assertFalse(gameListCreateGameComponent.passwordField.isManaged());
//    }
//
//    @Test
//    void onClose(){
//        gameListCreateGameComponent.onClose();
//        assertFalse(gameListCreateGameComponent.showPasswordCheckBox.isSelected());
//    }
//}
