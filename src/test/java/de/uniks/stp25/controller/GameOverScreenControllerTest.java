package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.component.RankedPlayerComponent;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import javax.inject.Provider;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameOverScreenControllerTest {

    @Mock
    App app;
    @Mock
    GamesApi gamesApi;
    @Mock
    PioneersApi pioneersApi;
    @Spy
    Subscriber subscriber;
    MusicSettingComponent musicSettingComponent = new MusicSettingComponent(null);
    GameOverScreenController controller;

    @Mock
    Provider<RankedPlayerComponent> rankedPlayerComponentProvider;
    @Mock
    RankedPlayerComponent rankedPlayerComponent;

    GameDto gameDto = new GameDto("19:00", "20:00", "game-id", "Cool Game", null, 3, true, null);
    PlayerDto p1 = new PlayerDto("1", "A1", "red", true, 5, null, null, 2, 2, false, false, null, null, 0);
    PlayerDto p2 = new PlayerDto("2", "B1", "blue", true, 10, null, null, 4, 1, false, false, null, null, 0);
    PlayerDto p3 = new PlayerDto("3", "C1", "green", true, 2, null, null, 1, 3, false, false, null, null, 0);

    @BeforeAll
    public static void initFX() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    void setUp() {
        controller = new GameOverScreenController();
        controller.app = app;
        controller.apiService = gamesApi;
        controller.pioneersApi = pioneersApi;
        controller.musicSettingComponent = this.musicSettingComponent;
        controller.subscriber = subscriber;
        controller.gameDto = gameDto;

        controller.musicContainer = new HBox();
        controller.rankingList = new ListView<>();
        controller.backToMainButton = new Button();
    }

    @Test
    void rankingList_CellFactory_CreatesRankedPlayerComponent() {
        when(pioneersApi.getPlayers("game-id")).thenReturn(Observable.just(Response.success(List.of(p1, p2, p3))));
        lenient().when(rankedPlayerComponentProvider.get()).thenReturn(rankedPlayerComponent);


        controller.rankedPlayerComponentProvider = rankedPlayerComponentProvider;
        controller.renderGameOverScreen();

        try {
            Thread.sleep(100);
        } catch (InterruptedException ignored) {
        }

        Platform.runLater(() -> {
            var cellFactory = controller.rankingList.getCellFactory();
            assertNotNull(cellFactory);

            var cell = cellFactory.call(controller.rankingList);
            assertNotNull(cell);
            // Ensure it was called for each player
            verify(rankedPlayerComponentProvider, times(3)).get();
        });

    }


    @Test
    void renderGameOverScreen_ShouldLoadPlayersAndAddMusicComponent() {
        assertNotNull(controller.gameDto);
        assertEquals("game-id", controller.gameDto._id());


        Response<List<PlayerDto>> response2 = Response.success(List.of(p1, p2, p3));

        when(pioneersApi.getPlayers(anyString())).thenReturn(Observable.just(response2));

        controller.renderGameOverScreen();

        try {
            Thread.sleep(100);
        } catch (InterruptedException ignored) {
        }

        assertTrue(controller.musicContainer.getChildren().contains(musicSettingComponent));
        assertEquals(3, controller.rankingList.getItems().size());
        // Highest score
        assertEquals("B1", controller.rankingList.getItems().get(0).userId());
        // Lowest score
        assertEquals("C1", controller.rankingList.getItems().get(2).userId());
    }

    @Test
    void backToMainScreen_ShouldDeleteGameAndRedirect() {
        Response<GameDto> response = Response.success(null);
        when(gamesApi.deleteGame("game-id")).thenReturn(Observable.just(response));

        controller.backToMainScreen();

        try {
            Thread.sleep(100);
        } catch (InterruptedException ignored) {
        }

        verify(app).show("/mainScreen");
    }


    @Test
    void renderGameOverScreen_ShouldHandlePlayerApiFailure() {
        Response<List<PlayerDto>> failedResponse = Response.error(500, okhttp3.ResponseBody.create(null, ""));
        when(pioneersApi.getPlayers("game-id")).thenReturn(Observable.just(failedResponse));

        controller.renderGameOverScreen();
        try {
            Thread.sleep(100);
        } catch (InterruptedException ignored) {
        }
        // nothing was added to the ranking list
        assertTrue(controller.rankingList.getItems().isEmpty());
    }


    @Test
    void destroy_ShouldDisposeSubscriber() {
        controller.destroy();
        verify(subscriber).dispose();
    }
}
