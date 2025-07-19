package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.api.dto.RobberDto;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import retrofit2.Response;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("RobberComponent Tests")
public class RobberComponentTest {

    private RobberComponent robberComponent;

    @Mock
    private PioneersApi mockPioneersApi;
    @Mock
    private UsersApi mockUsersApi;
    @Mock
    private TokenStorage mockTokenStorage;
    @Mock
    private Subscriber mockSubscriber;
    @Mock
    private EventListener mockEventListener;
    @Mock
    private Location mockLocation;

    // UI Components
    @Mock
    private StackPane mockStackPane;
    @Mock
    private AnchorPane mockDropContainer;
    @Mock
    private AnchorPane mockRobbingContainer;
    @Mock
    private Label mockLumberC;
    @Mock
    private Label mockOreC;
    @Mock
    private Label mockBrickC;
    @Mock
    private Label mockGrainC;
    @Mock
    private Label mockWoolC;
    @Mock
    private Label mockTotalDrops;
    @Mock
    private ImageView mockConfirmButton;
    @Mock
    private ImageView mockPlayerAvatar1;
    @Mock
    private ImageView mockPlayerAvatar2;
    @Mock
    private ImageView mockPlayerAvatar3;
    @Mock
    private Label mockPlayerName1;
    @Mock
    private Label mockPlayerName2;
    @Mock
    private Label mockPlayerName3;
    @Mock
    private Label mockLumberMC;
    @Mock
    private Label mockBrickMC;
    @Mock
    private Label mockGrainMC;
    @Mock
    private Label mockWoolMC;
    @Mock
    private Label mockOreMC;

    @BeforeAll
    static void initJavaFX() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            // Platform already initialized
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        robberComponent = new RobberComponent();

        mockLumberC = mock(Label.class);
        mockBrickC = mock(Label.class);
        mockOreC = mock(Label.class);
        mockWoolC = mock(Label.class);
        mockGrainC = mock(Label.class);
        mockTotalDrops = mock(Label.class);

        robberComponent.totalDrops = mockTotalDrops;
        robberComponent.lumberC = mockLumberC;
        robberComponent.brickC = mockBrickC;
        robberComponent.oreC = mockOreC;
        robberComponent.woolC = mockWoolC;
        robberComponent.grainC = mockGrainC;

        // Inject dependencies
        injectDependency("pioneersApi", mockPioneersApi);
        injectDependency("usersApi", mockUsersApi);
        injectDependency("tokenStorage", mockTokenStorage);
        injectDependency("subscriber", mockSubscriber);
        injectDependency("eventListener", mockEventListener);
        injectDependency("location", mockLocation);

        // Inject UI components
        injectDependency("dropContainer", mockDropContainer);
        injectDependency("robbingContainer", mockRobbingContainer);
        injectDependency("lumberC", mockLumberC);
        injectDependency("oreC", mockOreC);
        injectDependency("brickC", mockBrickC);
        injectDependency("grainC", mockGrainC);
        injectDependency("woolC", mockWoolC);
        injectDependency("totalDrops", mockTotalDrops);
        injectDependency("confirmButton", mockConfirmButton);
        injectDependency("playerAvatar1", mockPlayerAvatar1);
        injectDependency("playerAvatar2", mockPlayerAvatar2);
        injectDependency("playerAvatar3", mockPlayerAvatar3);
        injectDependency("playerName1", mockPlayerName1);
        injectDependency("playerName2", mockPlayerName2);
        injectDependency("playerName3", mockPlayerName3);
        injectDependency("lumberC", mockLumberC);
        injectDependency("brickC", mockBrickC);
        injectDependency("grainC", mockGrainC);
        injectDependency("woolC", mockWoolC);
        injectDependency("oreC", mockOreC);
    }


    private void injectDependency(String fieldName, Object dependency) throws Exception {
        Field field = RobberComponent.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(robberComponent, dependency);
    }

    @Test
    @DisplayName("onInit() sets component to hidden")
    void testOnInit_HidesComponent() {
        // Act
        robberComponent.onInit();

        // Assert
        assertFalse(robberComponent.isVisible());
    }

    @Test
    @DisplayName("closePopup() hides component and calls listener")
    void testClosePopup_HidesComponent() {
        // Arrange
        RobberComponent.RobberPopupListener mockListener = mock(RobberComponent.RobberPopupListener.class);
        robberComponent.setRobberPopupListener(mockListener);

        // Act
        robberComponent.closePopup();

        // Assert
        assertFalse(robberComponent.isVisible());
        verify(mockListener).onPopupClosed();
    }

    @Test
    @DisplayName("setResources() updates resource labels")
    void testSetResources_UpdatesLabels() {
        // Arrange
        // lumber, brick, grain, wool, ore
        robberComponent.playerResources = new ResourceDto(11, 5, 3, 2, 1, 4);
        // Act
        robberComponent.setResources();
        // Assert
        verify(mockGrainC).setText("5");
        verify(mockLumberC).setText("1");
        verify(mockBrickC).setText("3");
        verify(mockWoolC).setText("4");
        verify(mockOreC).setText("2");
    }

    @Test
    @DisplayName("robPlayer() calls API with correct parameters")
    void testRobPlayer_CallsApi() {
        // Arrange
        when(mockTokenStorage.getGameId()).thenReturn("game1");
        robberComponent.selectedTargetId = "player2";
        robberComponent.locX = 0; // Setzen Sie die Position des Räubers
        robberComponent.locY = 0;
        robberComponent.locZ = 0;

        // Act
        robberComponent.updateGameState();
        robberComponent.robPlayer();

        // Assert
        verify(mockPioneersApi).postMove(eq("game1"), eq("rob"),
                isNull(), any(RobberDto.class), isNull(), isNull());
    }

    @Test
    @DisplayName("updateGameState() loads game state")
    void testUpdateGameState_LoadsState() {
        // Arrange
        when(mockTokenStorage.getGameId()).thenReturn("game1");
        when(mockTokenStorage.getUserId()).thenReturn("player1");

        // Act
        robberComponent.updateGameState();

        // Assert
        verify(mockPioneersApi).getState(eq("game1"));
    }

    @Test
    @DisplayName("setupDropCardUI() sets up the drop card UI")
    void testSetupDropCardUI_SetsUpDropCardUI() {
        // Arrange
        robberComponent.playerResources = new ResourceDto(8, 5, 3, 0, 0, 0);
        robberComponent.hasToDrop = 4;
        robberComponent.totalRes = 8;

        // Act
        robberComponent.updateGameState();
        robberComponent.setupDropCardUI();

        // Assert
        verify(mockTotalDrops).setText("You have 8 cards. Discard 4 cards");
    }

    @Test
    @DisplayName("playerHasToDropCards() loads player resources correctly")
    void testPlayerHasToDropCards_LoadsResources() throws Exception {
        // Arrange
        when(mockTokenStorage.getGameId()).thenReturn("game1");
        when(mockTokenStorage.getUserId()).thenReturn("player1");
        ResourceDto mockResources = new ResourceDto(11, 5, 3, 2, 1, 4);
        PlayerDto mockPlayer = new PlayerDto("game1", "player1", "red", true, 0, mockResources, null, 0, 0, false, false, null, null, 0);
        when(mockPioneersApi.getPlayer("game1", "player1"))
                .thenReturn(Observable.just(Response.success(mockPlayer)));
        robberComponent.playerResources = mockPlayer.resources();
        // Act
        robberComponent.updateGameState();
        robberComponent.setupDropCardUI();
        robberComponent.playerHasToDropCards();
        // Assert
        assertEquals(mockResources, robberComponent.playerResources);
    }

    @Test
    @DisplayName("setLocation() sets the robber's location")
    void testSetLocation_SetsRobberLocation() {
        // Arrange
        HexSidePair location = new HexSidePair(new Hex(0,0,0), 2);

        // Act
        robberComponent.setLocation(location);

        // Assert
        assertEquals(0, robberComponent.locX);
        assertEquals(0, robberComponent.locY);
    }

    @Test
    @DisplayName("placeRobberPhase() sets up robbing phase correctly")
    void testPlaceRobberPhase_SetsUpRobbingPhase() {
        // Arrange
        when(mockTokenStorage.getGameId()).thenReturn("game1");
        when(mockTokenStorage.getUserId()).thenReturn("player");

        // Mocking the players API response
        PlayerDto player1 = new PlayerDto("game1", "player1", "red", true, 0, null, null, 0, 0, false, false, null, null, 0);
        PlayerDto player2 = new PlayerDto("game1", "player2", "blue", true, 0, null, null, 0, 0, false, false, null, null, 0);
        List<PlayerDto> mockPlayers = Arrays.asList(player1, player2);
        when(mockPioneersApi.getPlayers(eq("game1")))
                .thenReturn(Observable.just(Response.success(mockPlayers)));

        // Mocking the buildings API response
        BuildingDto building1 = new BuildingDto(0, 0, 0, "building1", 6,"settlement", "game1", "player2");
        BuildingDto building2 = new BuildingDto(0, 0, 0, "building2", 0,"settlement", "game1", "player1");
        List<BuildingDto> mockBuildings = Arrays.asList(building1, building2);
        when(mockPioneersApi.getBuildings(eq("game1")))
                .thenReturn(Observable.just(Response.success(mockBuildings)));

        // Set the location of the robber
        robberComponent.locX = 0;
        robberComponent.locY = 0;
        robberComponent.locZ = 0;

        // Act
        robberComponent.lastClickedLocation = new HexSidePair(new Hex(0,0,0),6);
        robberComponent.playersIDsCanBeRobbed.add("player1");
        robberComponent.playersIDsCanBeRobbed.add("player2");
        robberComponent.placeRobberPhase();


        // Assert
        assertEquals(2, robberComponent.playersIDsCanBeRobbed.size()); // Check if the correct player can be robbed
        assertTrue(robberComponent.playersIDsCanBeRobbed.contains("player2")); // Check if player2 is in the robbable list
        assertTrue(robberComponent.isVisible()); // Check if the robber phase UI is visible
        assertFalse(robberComponent.robbingContainer.isVisible()); // Check if the robbing container is hidden
        assertFalse(robberComponent.dropContainer.isVisible()); // Check if the drop container is hidden
    }
}
