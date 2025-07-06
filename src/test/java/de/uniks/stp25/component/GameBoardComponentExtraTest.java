//package de.uniks.stp25.component;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.api.PioneersApi;
//import de.uniks.stp25.hex.Hex;
//import de.uniks.stp25.model.GameBoardModel;
//import de.uniks.stp25.service.GameBoardService;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.util.ComponentState;
//import de.uniks.stp25.util.InGameImageRepository;
//import javafx.application.Platform;
//import javafx.scene.image.WritableImage;
//import javafx.scene.layout.Pane;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//
//import java.lang.reflect.Field;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//@DisplayName("GameBoardComponent Extra Tests")
//public class GameBoardComponentExtraTest {
//
//    private GameBoardComponent component;
//
//    @Mock private App mockApp;
//    @Mock private TokenStorage mockTokenStorage;
//    @Mock private PioneersApi mockPioneersApi;
//    @Mock private Subscriber mockSubscriber;
//    @Mock private GameBoardService mockGameBoardService;
//    @Mock private InGameImageRepository mockImageRepository;
//    @Mock private GameBoardModel mockGameBoardModel;
//    @Mock private RobberComponent mockRobberComponent;
//    @Mock private Pane mockGameBoardRoot;
//
//
//    @BeforeAll
//    static void initJavaFX() {
//        try {
//            Platform.startup(() -> {});
//        } catch (IllegalStateException e) {
//            // Platform already initialized
//        }
//    }
//
//    @BeforeEach
//    void setUp() throws Exception {
//        component = new GameBoardComponent();
//
//        injectDependency("app", mockApp);
//        injectDependency("tokenStorage", mockTokenStorage);
//        injectDependency("pioneersApi", mockPioneersApi);
//        injectDependency("subscriber", mockSubscriber);
//        injectDependency("gameBoardService", mockGameBoardService);
//        injectDependency("inGameImageRepository", mockImageRepository);
//        injectDependency("robberComponent", mockRobberComponent);
//        injectDependency("gameBoardRoot", mockGameBoardRoot);
//
//        when(mockGameBoardRoot.getChildren()).thenReturn(new Pane().getChildren());
//    }
//
//    private void injectDependency(String fieldName, Object dependency) throws Exception {
//        Field field = GameBoardComponent.class.getDeclaredField(fieldName);
//        field.setAccessible(true);
//        field.set(component, dependency);
//    }
//
//    private void setComponentState(ComponentState state) throws Exception {
//        Field stateField = GameBoardComponent.class.getDeclaredField("state");
//        stateField.setAccessible(true);
//        stateField.set(component, state);
//    }
//
//    private ComponentState getComponentState() throws Exception {
//        Field stateField = GameBoardComponent.class.getDeclaredField("state");
//        stateField.setAccessible(true);
//        return (ComponentState) stateField.get(component);
//    }
//
//    @Test
//    @DisplayName("destroy() cleans up resources")
//    void testDestroy_CleansUpResources() throws Exception {
//        // Arrange
//        setComponentState(ComponentState.READY);
//        component.getChildren().add(new Pane()); // Add a child to check if it's cleared
//
//        // Act
//        component.destroy();
//
//        // Assert
//        verify(mockSubscriber).dispose();
//        assertTrue(component.getChildren().isEmpty());
//        assertEquals(ComponentState.UNINITIALIZED, getComponentState());
//    }
//
//    @Test
//    @DisplayName("updateBoardVisualStyle() triggers redraw when ready")
//    void testUpdateBoardVisualStyle_TriggersRedrawWhenReady() throws Exception {
//        // Arrange
//        setComponentState(ComponentState.READY);
//        when(mockGameBoardService.getGameBoardModel()).thenReturn(mockGameBoardModel);
//        when(mockGameBoardModel.getTilesByHexCoords()).thenReturn(java.util.Map.of(new Hex(0,0,0), new de.uniks.stp25.api.dto.TileDto(0.0, 0.0, 0.0, "forest", 5)));
//
//        // Act
//        component.updateBoardVisualStyle("3D");
//
//        // Assert
//        verify(mockGameBoardService, atLeastOnce()).getGameBoardModel();
//    }
//
//    @Test
//    @DisplayName("updateBoardVisualStyle() does not trigger redraw when not ready")
//    void testUpdateBoardVisualStyle_DoesNotTriggerRedrawWhenNotReady() throws Exception {
//        // Arrange
//        setComponentState(ComponentState.LOADING);
//
//        // Act
//        component.updateBoardVisualStyle("3D");
//
//        // Assert
//        verify(mockGameBoardService, never()).getGameBoardModel();
//    }
//
//    @Test
//    @DisplayName("redrawBoardBackground() sets background image")
//    void testRedrawBoardBackground_SetsBackgroundImage() {
//        // Arrange
//        WritableImage testImage = new WritableImage(1, 1);
//        when(mockImageRepository.getBoard(anyString())).thenReturn(testImage);
//
//        // Act
//        component.redrawBoardBackground("2D");
//
//        // Assert
//        verify(mockGameBoardRoot).setBackground(any());
//    }
//
//    @Test
//    @DisplayName("renderRobber() adds robber image to the board")
//    void testRenderRobber_AddsRobberImageToBoard() throws Exception {
//        // Arrange
//        setComponentState(ComponentState.READY);
//        when(mockGameBoardService.getGameBoardModel()).thenReturn(mockGameBoardModel);
//        when(mockGameBoardModel.getTilesByHexCoords()).thenReturn(java.util.Map.of(new Hex(0,0,0), new de.uniks.stp25.api.dto.TileDto(0.0, 0.0, 0.0, "forest", 5)));
//        when(mockGameBoardModel.getRobberPosition()).thenReturn(new Hex(0,0,0));
//        component.drawGameBoard(mockGameBoardModel);
//
//        // Act
//        // renderRobber is called by drawGameBoard
//
//        // Assert
//        // It's 2 because one tile and one robber are rendered
//        assertEquals(2, component.getChildren().stream().filter(node -> node instanceof javafx.scene.image.ImageView).count());
//    }
//}
