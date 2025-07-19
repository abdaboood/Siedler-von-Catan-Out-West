package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.GameSettingsDto;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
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
import org.testfx.util.WaitForAsyncUtils;
import retrofit2.Response;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class InGameScreenControllerTest {
    @Mock
    App app;
    @Mock
    UsersApi usersApi;
    @Mock
    PioneersApi pioneersApi;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    InGameImageRepository imageRepo;
    @Spy
    Subscriber subscriber;

    InGameScreenController controller;


    @BeforeAll
    public static void initJavaFX() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    void setUp() {
        // Initialize the controller and its dependencies
        controller = new InGameScreenController();
        controller.app = app;
        controller.usersApi = usersApi;
        controller.pioneersApi = pioneersApi;
        controller.inGameImageRepository = imageRepo;
        controller.subscriber = subscriber;
        controller.tokenStorage = tokenStorage;


        // FXML UI elements
        controller.longestRoadPane = new StackPane();
        controller.longestRoadOwnerName = new Label();
        controller.longestRoadOwnerAvatar = new ImageView();

        // Mock any necessary methods or properties here
        when(tokenStorage.getAccessToken()).thenReturn("token");
    }


    @Test
    void updateLongestRoadWinner_ShouldDisplayWinnerInfo() {
        // Players
        PlayerDto p1 = new PlayerDto("1", "u1", "red", true, 3, null, null, 2, 1, false, false, null, null, 0);
        PlayerDto p2 = new PlayerDto("2", "userId", "blue", true, 5, null, null, 2, 5, false, false, null, null, 0);

        when(pioneersApi.getPlayers("game-id")).thenReturn(Observable.just(Response.success(List.of(p1, p2))));

        // Mock access token and user data
        when(tokenStorage.getAccessToken()).thenReturn("token");
        UserDto user = new UserDto("Bob", "avatar", "1234");
        when(usersApi.getUser("token", "userId")).thenReturn(Observable.just(Response.success(user)));


        Platform.runLater(() -> {
            controller.updateLongestRoadWinner();
            WaitForAsyncUtils.waitForFxEvents();
            // Assertions
            assertEquals("Bob", controller.longestRoadOwnerName.getText());
            assertTrue(controller.longestRoadPane.isVisible());
            assertEquals("userId", controller.lastLongestRoadOwnerId);
        });
    }

    @Test
    void updateLongestRoadWinner_ShouldDoNothingIfNoOneQualifies() {
        // Players
        PlayerDto p1 = new PlayerDto("1", "u1", "red", true, 3, null, null, 2, 1, false, false, null, null, 0);
        PlayerDto p2 = new PlayerDto("2", "userId", "blue", true, 5, null, null, 2, 1, false, false, null, null, 0);

        when(pioneersApi.getPlayers("game-id")).thenReturn(Observable.just(Response.success(List.of(p1, p2))));

        Platform.runLater(() -> {
            controller.updateLongestRoadWinner();
            // No one has the longest road, so nothing should change
            assertNull(controller.longestRoadPlayer);
        });
    }


    @Test
    void checkForGameWinner_ShouldShowGameOverScreen() {
        // Setup game with 3 victory points
        GameSettingsDto settings = new GameSettingsDto(2, 3, null, false, 0);
        GameDto gameDto = new GameDto("19:00", "20:00", "game-id", "Cool Game", null, 3, true, settings);
        controller.gameDto = gameDto;

        // Add a player that meets the victory condition
        PlayerDto winner = new PlayerDto("1", "u1", "red", true, 5, null, null, 4, 1, false, false, null, null, 0);
        when(pioneersApi.getPlayers("game-id")).thenReturn(Observable.just(Response.success(List.of(winner))));

        Platform.runLater(() -> {
            try {
                controller.checkForGameWinner();
                // Wait for JavaFX thread and PauseTransition of the banner
                WaitForAsyncUtils.waitForFxEvents();
                Thread.sleep((long) Duration.seconds(2.5).toMillis());

                // Assert game over screen was shown
                verify(app).show("/gameOverScreen", Map.of("gameDto", gameDto));

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void checkForGameWinner_ShouldDoNothingIfNoWinner() {
        // Setup game with 3 victory points
        GameSettingsDto settings = new GameSettingsDto(2, 3, null, false, 0);
        controller.gameDto = new GameDto("19:00", "20:00", "game-id", "Cool Game", null, 3, true, settings);

        // Add a player that meets the victory condition
        PlayerDto p1 = new PlayerDto("1", "u1", "red", true, 4, null, null, 2, 1, false, false, null, null, 0);
        PlayerDto p2 = new PlayerDto("2", "u2", "blue", true, 7, null, null, 2, 1, false, false, null, null, 0);
        when(pioneersApi.getPlayers("game-id")).thenReturn(Observable.just(Response.success(List.of(p1, p2))));

        Platform.runLater(() -> {
            try {
                controller.checkForGameWinner();
                // Wait for JavaFX thread and PauseTransition of the banner
                WaitForAsyncUtils.waitForFxEvents();
                Thread.sleep((long) Duration.seconds(2.5).toMillis());

                // Assert game over screen was shown
                verify(app, never()).show(eq("/gameOverScreen"), any());

            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }


}
