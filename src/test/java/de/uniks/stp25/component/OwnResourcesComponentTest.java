package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OwnResourcesComponentTest {

    @Mock
    TokenStorage tokenStorage;
    @Mock
    PioneersApi pioneersApi;
    @Mock
    EventListener listener;
    @Mock
    Subscriber subscriber;
    @Mock
    InGameImageRepository inGameImageRepository;

    private OwnResourcesComponent component;

    @BeforeAll
    static void initJavaFx() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException ignored) {
            // already initialized
        }
    }

    @BeforeEach
    void setUp() {
        component = new OwnResourcesComponent();

        component.inGameImageRepository = inGameImageRepository;
        component.tokenStorage = tokenStorage;
        component.pioneersApi = pioneersApi;
        component.listener = listener;
        component.subscriber = subscriber;

        component.brickImageView = new ImageView();
        component.lumberImageView = new ImageView();
        component.oreImageView = new ImageView();
        component.woolImageView = new ImageView();
        component.grainImageView = new ImageView();

        component.bricksLabel = new Label();
        component.lumbersLabel = new Label();
        component.oresLabel = new Label();
        component.grainLabel = new Label();
        component.woolLabel = new Label();

        component.ownResourceComponentRoot = new GridPane();

        component.initialize();
    }

    @Test
    void testInitializeSetsAllLabelsToZeroAndStyles() {
        for (Label lbl : new Label[]{
                component.bricksLabel,
                component.lumbersLabel,
                component.oresLabel,
                component.grainLabel,
                component.woolLabel
        }) {
            assertEquals("0", lbl.getText(), "Label-Text sollte '0' sein");
            assertTrue(lbl.getStylesheets().contains("de/uniks/stp25/fonts/style.css"),
                    "Stylesheet fehlt auf Label");
            assertTrue(lbl.getStyleClass().contains("labels"),
                    "Style-Class 'labels' fehlt auf Label");
        }
    }

    @Test
    @DisplayName("initOwnResourceListener() updates resource labels for matching user")
    void testInitOwnResourceListenerUpdatesLabels() {
        // Arrange
        ResourceDto resources = new ResourceDto(0, 2, 3, 4, 5, 6);
        PlayerDto player = new PlayerDto(
                "game1",
                "user1",
                "red", true, 0,
                resources,
                null, 0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayers("game1"))
                .thenReturn(Observable.just(Response.success(List.of(player))));

        // Act
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            component.initOwnResourceListener("game1", "user1");
            latch.countDown();
        });
        try {
            assertTrue(latch.await(1, TimeUnit.SECONDS), "Listener callback timed out");
            Thread.sleep(100);  // Zeit für Platform.runLater inside updateResources
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // Assert
        assertEquals("3", component.bricksLabel.getText(), "Brick count");
        assertEquals("5", component.lumbersLabel.getText(), "Lumber count");
        assertEquals("4", component.oresLabel.getText(), "Ore count");
        assertEquals("2", component.grainLabel.getText(), "Grain count");
        assertEquals("6", component.woolLabel.getText(), "Wool count");
    }

    @Test
    @DisplayName("initOwnResourceListener() does not update labels for non-matching user")
    void testInitOwnResourceListenerNonMatchingUser() {
        // Arrange
        ResourceDto resources = new ResourceDto(0, 1, 2, 3, 4, 5);
        PlayerDto other = new PlayerDto(
                "game1", "otherUser", "blue", true, 0,
                resources, null, 0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayers("game1"))
                .thenReturn(Observable.just(Response.success(List.of(other))));

        // Act
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            component.initOwnResourceListener("game1", "user1");
            latch.countDown();
        });
        try {
            assertTrue(latch.await(1, TimeUnit.SECONDS));
            Thread.sleep(50);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // Assert
        assertEquals("0", component.bricksLabel.getText(), "Brick label unchanged");
        assertEquals("0", component.lumbersLabel.getText(), "Lumber label unchanged");
        assertEquals("0", component.oresLabel.getText(), "Ore label unchanged");
        assertEquals("0", component.grainLabel.getText(), "Grain label unchanged");
        assertEquals("0", component.woolLabel.getText(), "Wool label unchanged");
    }

    @Test
    @DisplayName("initOwnResourceListener() handles error gracefully")
    void testInitOwnResourceListenerOnError() {
        // Arrange
        when(pioneersApi.getPlayers("game1"))
                .thenReturn(Observable.error(new RuntimeException("API down")));

        // Act
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            component.initOwnResourceListener("game1", "user1");
            latch.countDown();
        });
        try {
            assertTrue(latch.await(1, TimeUnit.SECONDS));
            Thread.sleep(50);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // Assert
        assertEquals("0", component.bricksLabel.getText(), "Brick label unchanged on error");
        assertEquals("0", component.lumbersLabel.getText(), "Lumber label unchanged on error");
        assertEquals("0", component.oresLabel.getText(), "Ore label unchanged on error");
        assertEquals("0", component.grainLabel.getText(), "Grain label unchanged on error");
        assertEquals("0", component.woolLabel.getText(), "Wool label unchanged on error");
    }
}
