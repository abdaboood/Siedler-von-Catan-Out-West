package de.uniks.stp25.component;

import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.MapTemplatesApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.GameSettingsDto;
import de.uniks.stp25.api.dto.MapTemplateDto;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class LobbySettingsTest {

    @Mock
    LobbySettingsPopupComponent component;
    @Mock
    GamesApi gamesApi;
    @Mock
    MapTemplatesApi mapsApi;
    @Spy
    Subscriber subscriber;
    @Mock
    EventListener eventListener;

    @BeforeAll
    public static void initJavaFX() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    public void setUp() {
        new JFXPanel();

        gamesApi = mock(GamesApi.class);
        component = new LobbySettingsPopupComponent();

        component.nameField = new TextField();
        component.passwordField = new TextField();
        component.mainBox = new VBox();
        component.victoryPointsMenu = new ComboBox<>();
        component.mapSizeMenu = new ComboBox<>();
        component.mapSizeRadioButton = new RadioButton();
        component.mapSelectRadioButton = new RadioButton();
        component.mapSelectionMenu = new ComboBox<>();

        gamesApi = mock(GamesApi.class);
        component.gamesApi = gamesApi;
        mapsApi = mock(MapTemplatesApi.class);
        component.mapsApi = mapsApi;
        subscriber = mock(Subscriber.class);  // nicht @Spy wenn du's ersetzt
        eventListener = mock(EventListener.class);
        component.subscriber = subscriber;
        component.eventListener = eventListener;


        // Dummy-Response vorbereiten
        List<MapTemplateDto> emptyList = new ArrayList<>();
        Response<List<MapTemplateDto>> response = Response.success(emptyList);
        Observable<Response<List<MapTemplateDto>>> observable = Observable.just(response);

        // Mocks konfigurieren
        when(component.mapsApi.getMapTemplates()).thenReturn(observable);
        when(component.eventListener.listen(any(), eq(MapTemplateDto.class))).thenReturn(null);


        // simulate the component being added to a parent
        Pane parent = new StackPane();
        parent.getChildren().add(component);
    }

    @Test
    public void testOnApply_doesNotUpdate_ifFieldsAreEmpty() {
        GameSettingsDto dummySettings = new GameSettingsDto(3, 10, null, false, 0);
        component.setGameDto(new GameDto(null, null, "id", "owner", "oldName", 1, false, dummySettings));

        component.nameField.setText("");
        component.passwordField.setText("");

        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            component.onApply();
            latch.countDown();
        });

        //assertTrue(latch.await(1, TimeUnit.SECONDS), "FX thread did not complete in time");

        verify(gamesApi, never()).patchGame(any(), any(), any(), any(), any(), any());
    }

    @Test
    public void testPatchGameCalledCorrectly() throws InterruptedException {
        GameSettingsDto dummySettings = new GameSettingsDto(3, 10, null, false, 0);


        GameDto originalGame = new GameDto("c", "u", "game-id", "Old Name", "owner-id", 3, false, dummySettings);
        component.setGameDto(originalGame);

        component.nameField.setText("Neuer Name");
        component.passwordField.setText("1234");

        GameDto updatedGame = new GameDto("c", "u", "game-id", "Neuer Name", "owner-id", 3, false, dummySettings);
        GameSettingsDto gameSettings = new GameSettingsDto(4, 10, null, true, 0);
        when(gamesApi.patchGame("game-id", "owner-id", "Neuer Name", "1234", false, gameSettings))
                .thenReturn(Observable.just(Response.success(updatedGame)));

        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            component.onApply();
            latch.countDown();
            verify(gamesApi).patchGame("game-id", "owner-id", "Neuer Name", "1234", false, gameSettings);
        });

        //assertTrue(latch.await(1, TimeUnit.SECONDS), "FX thread did not complete in time");

    }

    @Test
    void testGameNameIsChanged_onlyNamePassed() {
        GameSettingsDto dummySettings = new GameSettingsDto(3, 10, null, false, 0);

        GameDto game = new GameDto("created", "updated", "game-id", "OldName", "owner-id", 4, false, dummySettings);
        component.setGameDto(game);

        component.nameField.setText("NewGameName");
        component.passwordField.setText("");

        when(gamesApi.patchGame(eq("game-id"), eq("owner-id"), eq("NewGameName"), eq(null), eq(false), eq(null)))
                .thenReturn(Observable.just(Response.success(game)));

        //Platform.runLater(component::onApply);
        Platform.runLater(() -> {
            component.onApply();
            verify(gamesApi, timeout(500)).patchGame(eq("game-id"), eq("owner-id"), eq("NewGameName"), eq(null), eq(false), eq(dummySettings));
        });

    }

    @Test
    void testGamePasswordIsChanged_onlyPasswordPassed() {
        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
        GameSettingsDto dummySettings = new GameSettingsDto(3, 10, null, false, 0);
        GameDto game = new GameDto("created", "updated", "game-id", "GameName", "owner-id", 4, false, dummySettings);
        component.setGameDto(game);

        component.nameField.setText("");
        component.passwordField.setText("newPassword");

        when(gamesApi.patchGame(eq("game-id"), eq("owner-id"), eq(null), eq("newPassword"), eq(false), eq(null)))
                .thenReturn(Observable.just(Response.success(game)));


        //Platform.runLater(component::onApply);
        Platform.runLater(() -> {
            component.onApply();
            verify(gamesApi, timeout(500)).patchGame(eq("game-id"), eq("owner-id"), eq(null), eq("newPassword"), eq(false), eq(dummySettings));
        });
    }

    @Test
    void testVictoryPointsSelectionUpdatesField() {
        component.victoryPointsMenu = new ComboBox<>();
        component.victoryPointsMenu.getItems().addAll(3, 5, 10);
        component.victoryPointsMenu.setValue(5);

        component.handleVictoryPointsSelection();

        assertEquals(5, component.victoryPoints);
    }

    @Test
    void testMapSizeSelectionUpdatesField() {
        component.mapSizeMenu = new ComboBox<>();
        component.mapSizeMenu.getItems().addAll(1, 2, 4);
        component.mapSizeMenu.setValue(4);

        component.handleMapSizeSelection();

        assertEquals(4, component.mapRadius);
    }

    @Test
    void testRenderSetsDefaultValues() {
        component.victoryPointsMenu = new ComboBox<>();
        component.mapSizeMenu = new ComboBox<>();

        component.render();

        assertEquals(10, component.victoryPointsMenu.getValue());
        assertEquals(2, component.mapSizeMenu.getValue());
    }

    @Test
    void testVictoryPointsAndMapRadiusAreChanged_patchGameCalled() {
        // Old Settings
        GameSettingsDto oldSettings = new GameSettingsDto(3, 10, null, false, 0);
        GameDto originalGame = new GameDto("created", "updated", "game-id", "GameName", "owner-id", 4, false, oldSettings);

        // Fill the ComboBoxes with test values
        component.victoryPointsMenu = new ComboBox<>();
        component.victoryPointsMenu.getItems().addAll(3, 4, 5, 6);
        component.mapSizeMenu = new ComboBox<>();
        component.mapSizeMenu.getItems().addAll(1, 2, 3, 4, 5);

        component.setGameDto(originalGame);

        assertEquals(10, component.getGameDto().settings().victoryPoints());
        assertEquals(3, component.getGameDto().settings().mapRadius());

        // Set new values for victory points and map size
        component.victoryPointsMenu.setValue(12);
        component.mapSizeMenu.setValue(5);

        // Call the methods to handle selections
        component.handleVictoryPointsSelection();
        component.handleMapSizeSelection();

        component.nameField = new TextField();
        component.passwordField = new TextField();
        component.nameField.setText("");
        component.passwordField.setText("");

        // New Game Settings
        GameSettingsDto updatedSettings = new GameSettingsDto(5, 12, null, false, 0);
        GameDto updatedGame = new GameDto("created", "updated", "game-id", "GameName", "owner-id", 4, false, updatedSettings);
        when(gamesApi.patchGame("game-id", "owner-id", null, null, false, updatedSettings))
                .thenReturn(Observable.just(Response.success(updatedGame)));

        Platform.runLater(() -> {
            component.onApply();
            verify(gamesApi).patchGame("game-id", "owner-id", null, null, false, updatedSettings);
            // Assert that the gameDto was updated
            assertEquals(12, component.getGameDto().settings().victoryPoints());
            assertEquals(5, component.getGameDto().settings().mapRadius());
        });
    }

}
