//package de.uniks.stp25.component;
//
//import de.uniks.stp25.api.GamesApi;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import io.reactivex.rxjava3.core.Observable;
//import javafx.application.Platform;
//import javafx.embed.swing.JFXPanel;
//import javafx.scene.control.TextField;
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
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//public class LobbySettingsTest {
//
//    @Mock
//    LobbySettingsPopupComponent component;
//    @Mock
//    GamesApi gamesApi;
//
//    @BeforeAll
//    public static void initJavaFX() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException ignored) {
//        }
//    }
//
//    @BeforeEach
//    public void setUp() {
//        new JFXPanel();
//
//        gamesApi = mock(GamesApi.class);
//        component = new LobbySettingsPopupComponent();
//
//        component.nameField = new TextField();
//        component.passwordField = new TextField();
//        component.mainBox = new VBox();
//
//        gamesApi = mock(GamesApi.class);
//        component.gamesApi = gamesApi;
//
//        // simulate the component being added to a parent
//        Pane parent = new StackPane();
//        parent.getChildren().add(component);
//    }
//
//    @Test
//    public void testOnApply_doesNotUpdate_ifFieldsAreEmpty() throws InterruptedException {
//        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//        GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//        component.setGameDto(new GameDto(null, null, "id", "owner", "oldName", 1, false,dummySettings));
//
//        component.nameField.setText("");
//        component.passwordField.setText("");
//
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            component.onApply();
//            latch.countDown();
//        });
//
//        assertTrue(latch.await(1, TimeUnit.SECONDS), "FX thread did not complete in time");
//
//        verify(gamesApi, never()).patchGame(any(), any(), any(), any(), any(), any());
//    }
//
//    @Test
//    public void testPatchGameCalledCorrectly() throws InterruptedException {
//        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//        GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//
//
//        GameDto originalGame = new GameDto("c", "u", "game-id", "Old Name", "owner-id", 3, false,dummySettings);
//        component.setGameDto(originalGame);
//
//        component.nameField.setText("Neuer Name");
//        component.passwordField.setText("1234");
//
//        GameDto updatedGame = new GameDto("c", "u", "game-id", "Neuer Name", "owner-id", 3, false,dummySettings);
//        GameSettingsDto gameSettings = new GameSettingsDto(3, 10);
//        when(gamesApi.patchGame("game-id", "owner-id", "Neuer Name", "1234", false, gameSettings))
//                .thenReturn(Observable.just(Response.success(updatedGame)));
//
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            component.onApply();
//            latch.countDown();
//        });
//
//        assertTrue(latch.await(1, TimeUnit.SECONDS), "FX thread did not complete in time");
//
//        verify(gamesApi).patchGame("game-id", "owner-id", "Neuer Name", "1234", false, gameSettings);
//    }
//
//    @Test
//    void testGameNameIsChanged_onlyNamePassed() {
//        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//        GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//
//        GameDto game = new GameDto("created", "updated", "game-id", "OldName", "owner-id", 4, false,dummySettings);
//        component.setGameDto(game);
//
//        component.nameField.setText("NewGameName");
//        component.passwordField.setText("");
//
//        when(gamesApi.patchGame(eq("game-id"), eq("owner-id"), eq("NewGameName"), eq(null), eq(false), eq(null)))
//                .thenReturn(Observable.just(Response.success(game)));
//
//        Platform.runLater(component::onApply);
//
//        verify(gamesApi, timeout(500)).patchGame(eq("game-id"), eq("owner-id"), eq("NewGameName"), eq(null), eq(false), eq(dummySettings));
//    }
//
//    @Test
//    void testGamePasswordIsChanged_onlyPasswordPassed() {
//        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
//        GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//        GameDto game = new GameDto("created", "updated", "game-id", "GameName", "owner-id", 4, false,dummySettings);
//        component.setGameDto(game);
//
//        component.nameField.setText("");
//        component.passwordField.setText("newPassword");
//
//        when(gamesApi.patchGame(eq("game-id"), eq("owner-id"), eq(null), eq("newPassword"), eq(false), eq(null)))
//                .thenReturn(Observable.just(Response.success(game)));
//
//
//        Platform.runLater(component::onApply);
//        verify(gamesApi, timeout(500)).patchGame(eq("game-id"), eq("owner-id"), eq(null), eq("newPassword"), eq(false), eq(dummySettings));
//    }
//
//}
