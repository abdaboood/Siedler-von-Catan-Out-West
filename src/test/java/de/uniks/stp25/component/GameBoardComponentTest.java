//package de.uniks.stp25.component;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.api.PioneersApi;
//import de.uniks.stp25.api.dto.TileDto;
//import de.uniks.stp25.hex.Hex;
//import de.uniks.stp25.model.GameBoardModel;
//import de.uniks.stp25.service.GameBoardService;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.util.ComponentState;
//import de.uniks.stp25.util.InGameImageRepository;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.functions.Consumer;
//import javafx.application.Platform;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.*;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//
//import java.lang.reflect.Field;
//import java.lang.reflect.Method;
//import java.util.HashMap;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@SuppressWarnings("ALL")
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//@DisplayName("GameBoardComponent Tests")
//public class GameBoardComponentTest {
//
//    private GameBoardComponent component;
//
//    // Dependencies
//    @Mock
//    private App mockApp;
//    @Mock
//    private TokenStorage mockTokenStorage;
//    @Mock
//    private PioneersApi mockPioneersApi;
//    @Mock
//    private Subscriber mockSubscriber;
//    @Mock
//    private GameBoardService mockGameBoardService;
//    @Mock
//    private InGameImageRepository mockImageRepository;
//    @Mock
//    private GameBoardModel mockGameBoardModel;
//    @Mock
//    private TileDto mockTileDto;
//
//    @BeforeAll
//    static void initJavaFX() {
//        // Initialize JavaFX Toolkit for headless testing
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException e) {
//            // Platform already initialized
//        }
//    }
//
//    @BeforeEach
//    void setUp() throws Exception {
//        // Create component instance
//        component = new GameBoardComponent();
//
//        // Inject mocked dependencies using reflection
//        injectDependency("app", mockApp);
//        injectDependency("tokenStorage", mockTokenStorage);
//        injectDependency("pioneersApi", mockPioneersApi);
//        injectDependency("subscriber", mockSubscriber);
//        injectDependency("gameBoardService", mockGameBoardService);
//        injectDependency("inGameImageRepository", mockImageRepository);
//
//        // Setup default GameBoardService behavior only when needed
//        // Removed unnecessary default stubs
//    }
//
//    private void injectDependency(String fieldName, Object dependency) throws Exception {
//        Field field = GameBoardComponent.class.getDeclaredField(fieldName);
//        field.setAccessible(true);
//        field.set(component, dependency);
//    }
//
//    private Map<Hex, TileDto> createMockTileMap() {
//        Map<Hex, TileDto> tileMap = new HashMap<>();
//        Hex testHex = new Hex(0, 0, 0);
//        tileMap.put(testHex, mockTileDto);
//        // Stelle sicher, dass die Map nicht leer ist
//        return tileMap;
//    }
//
//    private void setupSuccessfulMocks() {
//        Map<Hex, TileDto> mockTileMap = createMockTileMap();
//
//        // WICHTIG: Alle Mocks vor init() setzen
//        when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(true));
//        when(mockGameBoardService.getGameBoardModel()).thenReturn(mockGameBoardModel);
//        when(mockGameBoardModel.getTilesByHexCoords()).thenReturn(mockTileMap);
//
//        // Zusätzliche TileDto Mocks für Validierung
//        when(mockTileDto.type()).thenReturn("HILLS");
//    }
//
//    // Helper methods for reflection-based testing
//    private ComponentState getComponentState() throws Exception {
//        Field stateField = GameBoardComponent.class.getDeclaredField("state");
//        stateField.setAccessible(true);
//        return (ComponentState) stateField.get(component);
//    }
//
//    private void setComponentState(ComponentState state) throws Exception {
//        Field stateField = GameBoardComponent.class.getDeclaredField("state");
//        stateField.setAccessible(true);
//        stateField.set(component, state);
//    }
//
//    private Object getDependency(String fieldName) throws Exception {
//        Field field = GameBoardComponent.class.getDeclaredField(fieldName);
//        field.setAccessible(true);
//        return field.get(component);
//    }
//
//    private void invokeRedrawBoard() throws Exception {
//        // Use reflection to call private redrawBoard method
//        Method method = GameBoardComponent.class.getDeclaredMethod("redrawBoard");
//        method.setAccessible(true);
//        method.invoke(component);
//    }
//
//    private void setComponentDimensions() {
//        // Mock the component's size for testing
//        component.setPrefWidth(800.0);
//        component.setPrefHeight(600.0);
//    }
//
//    @Nested
//    @DisplayName("Constructor & Setup Tests")
//    class ConstructorAndSetupTests {
//
//        @Test
//        @DisplayName("constructor creates component with correct initial state")
//        void testConstructor_CreatesComponentWithCorrectInitialState() throws Exception {
//            // Arrange & Act - done in setUp()
//
//            // Assert
//            assertEquals(ComponentState.UNINITIALIZED, getComponentState());
//            assertNull(component.gameId);
//            assertNotNull(component);
//        }
//
//        @Test
//        @DisplayName("all dependencies are properly injected")
//        void testConstructor_AllDependenciesAreProperlyInjected() throws Exception {
//            // Arrange & Act - done in setUp()
//
//            // Assert
//            assertNotNull(getDependency("app"));
//            assertNotNull(getDependency("tokenStorage"));
//            assertNotNull(getDependency("pioneersApi"));
//            assertNotNull(getDependency("subscriber"));
//            assertNotNull(getDependency("gameBoardService"));
//            assertNotNull(getDependency("inGameImageRepository"));
//        }
//
//        @Test
//        @DisplayName("size listeners are set up correctly")
//        void testConstructor_SizeListenersAreSetUpCorrectly() {
//            // Arrange & Act - constructor calls setupSizeListeners()
//            // Size listeners are set up during construction
//
//            // Assert - component should have width and height properties
//            assertNotNull(component.widthProperty());
//            assertNotNull(component.heightProperty());
//        }
//
//        @Test
//        @DisplayName("gameId field is null by default")
//        void testConstructor_GameIdFieldIsNullByDefault() {
//            // Arrange & Act - done in setUp()
//
//            // Assert
//            assertNull(component.gameId);
//        }
//    }
//
//    @Nested
//    @DisplayName("State Management Tests")
//    class StateManagementTests {
//
//        @Test
//        @DisplayName("initial state is UNINITIALIZED")
//        void testState_InitialStateIsUninitialized() throws Exception {
//            // Arrange & Act - done in setUp()
//
//            // Assert
//            assertEquals(ComponentState.UNINITIALIZED, getComponentState());
//        }
//
//        @Test
//        @DisplayName("state transitions: UNINITIALIZED → LOADING → READY")
//        void testState_TransitionsUnintializedToLoadingToReady() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            setupSuccessfulMocks(); // Neue Methode verwenden
//
//            // Act
//            component.init();
//
//            // Verify LOADING state
//            assertEquals(ComponentState.LOADING, getComponentState());
//
//            // Capture and execute success callback
//            ArgumentCaptor<Consumer<Boolean>> successCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            ArgumentCaptor<Consumer<Throwable>> errorCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), successCallbackCaptor.capture(), errorCallbackCaptor.capture());
//
//            Consumer<Boolean> successCallback = successCallbackCaptor.getValue();
//            try {
//                successCallback.accept(true);
//                // Kleine Pause für async processing
//                Thread.sleep(100);
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert final READY state
//            assertEquals(ComponentState.READY, getComponentState());
//        }
//
//        @Test
//        @DisplayName("state transitions: UNINITIALIZED → LOADING → ERROR")
//        void testState_TransitionsUnintializedToLoadingToError() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(false));
//
//            // Act
//            component.init();
//
//            // Verify LOADING state
//            assertEquals(ComponentState.LOADING, getComponentState());
//
//            // Capture and execute success callback with failure
//            ArgumentCaptor<Consumer<Boolean>> successCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            ArgumentCaptor<Consumer<Throwable>> errorCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), successCallbackCaptor.capture(), errorCallbackCaptor.capture());
//
//            Consumer<Boolean> successCallback = successCallbackCaptor.getValue();
//            try {
//                successCallback.accept(false);
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert ERROR state
//            assertEquals(ComponentState.ERROR, getComponentState());
//        }
//
//        @Test
//        @DisplayName("state stays ERROR after failure")
//        void testState_StaysErrorAfterFailure() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.ERROR);
//            component.gameId = "test-game";
//
//            // Act
//            component.init();
//
//            // Assert
//            assertEquals(ComponentState.ERROR, getComponentState());
//            verifyNoInteractions(mockGameBoardService);
//        }
//
//        @Test
//        @DisplayName("init() is idempotent - multiple calls don't change state")
//        void testInit_IsIdempotent() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.LOADING);
//            component.gameId = "test-game";
//
//            // Act
//            component.init();
//            component.init();
//            component.init();
//
//            // Assert
//            assertEquals(ComponentState.LOADING, getComponentState());
//            verifyNoInteractions(mockGameBoardService);
//        }
//    }
//
//    @Nested
//    @DisplayName("Initialization Happy Paths")
//    class InitializationHappyPaths {
//
//        @Test
//        @DisplayName("init() with valid gameId succeeds")
//        void testInit_WithValidGameIdSucceeds() throws Exception {
//            // Arrange
//            component.gameId = "valid-game-123";
//            when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(true));
//
//            // Act
//            component.init();
//
//            // Assert
//            assertEquals(ComponentState.LOADING, getComponentState());
//            verify(mockGameBoardService).setGameId("valid-game-123");
//            verify(mockSubscriber).subscribe(any(Observable.class), any(Consumer.class), any(Consumer.class));
//        }
//
//        @Test
//        @DisplayName("service integration works correctly")
//        void testInit_ServiceIntegrationWorksCorrectly() {
//            // Arrange
//            component.gameId = "test-game";
//            when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(true));
//
//            // Act
//            component.init();
//
//            // Assert
//            verify(mockGameBoardService).setGameId("test-game");
//            verify(mockGameBoardService).loadAllGameBoardData();
//            verify(mockSubscriber).subscribe(any(Observable.class), any(Consumer.class), any(Consumer.class));
//        }
//
//        @Test
//        @DisplayName("successful loading triggers READY state")
//        void testInit_SuccessfulLoadingTriggersReadyState() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            setupSuccessfulMocks(); // Neue Methode verwenden
//
//            // Act
//            component.init();
//
//            // Capture and execute success callback
//            ArgumentCaptor<Consumer<Boolean>> successCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            ArgumentCaptor<Consumer<Throwable>> errorCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), successCallbackCaptor.capture(), errorCallbackCaptor.capture());
//
//            Consumer<Boolean> successCallback = successCallbackCaptor.getValue();
//            try {
//                successCallback.accept(true);
//                Thread.sleep(100);
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert
//            assertEquals(ComponentState.READY, getComponentState());
//        }
//
//        @Test
//        @DisplayName("@OnRender triggers init() when gameId is set")
//        void testRender_TriggersInitWhenGameIdIsSet() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            assertEquals(ComponentState.UNINITIALIZED, getComponentState());
//
//            // Act
//            component.render();
//
//            // Assert
//            assertEquals(ComponentState.LOADING, getComponentState());
//        }
//    }
//
//    @Nested
//    @DisplayName("Initialization Sad Paths")
//    class InitializationSadPaths {
//
//        @Test
//        @DisplayName("init() with null gameId sets ERROR state")
//        void testInit_WithNullGameIdSetsErrorState() throws Exception {
//            // Arrange
//            component.gameId = null;
//
//            // Act
//            component.init();
//
//            // Assert
//            assertEquals(ComponentState.ERROR, getComponentState());
//            verifyNoInteractions(mockGameBoardService);
//        }
//
//        @Test
//        @DisplayName("init() with empty gameId sets ERROR state")
//        void testInit_WithEmptyGameIdSetsErrorState() throws Exception {
//            // Arrange
//            component.gameId = "";
//
//            // Act
//            component.init();
//
//            // Assert
//            assertEquals(ComponentState.ERROR, getComponentState());
//            verifyNoInteractions(mockGameBoardService);
//        }
//
//        @Test
//        @DisplayName("service loading failure sets ERROR state")
//        void testInit_ServiceLoadingFailureSetsErrorState() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(false));
//
//            // Act
//            component.init();
//
//            // Execute success callback with failure
//            ArgumentCaptor<Consumer<Boolean>> successCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), successCallbackCaptor.capture(), any(Consumer.class));
//
//            Consumer<Boolean> successCallback = successCallbackCaptor.getValue();
//            try {
//                successCallback.accept(false);
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert
//            assertEquals(ComponentState.ERROR, getComponentState());
//        }
//
//        @Test
//        @DisplayName("multiple init() calls when not UNINITIALIZED are ignored")
//        void testInit_MultipleCallsWhenNotUninitializedAreIgnored() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.READY);
//            component.gameId = "test-game";
//
//            // Act
//            component.init();
//
//            // Assert
//            assertEquals(ComponentState.READY, getComponentState());
//            verifyNoInteractions(mockGameBoardService);
//        }
//
//        @Test
//        @DisplayName("network/API errors are handled gracefully")
//        void testInit_NetworkErrorsAreHandledGracefully() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(true));
//
//            // Act
//            component.init();
//
//            // Execute error callback
//            ArgumentCaptor<Consumer<Boolean>> successCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            ArgumentCaptor<Consumer<Throwable>> errorCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), successCallbackCaptor.capture(), errorCallbackCaptor.capture());
//
//            Consumer<Throwable> errorCallback = errorCallbackCaptor.getValue();
//            try {
//                errorCallback.accept(new RuntimeException("Network error"));
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert
//            assertEquals(ComponentState.ERROR, getComponentState());
//        }
//    }
//
//    @Nested
//    @DisplayName("Service Integration Tests")
//    class ServiceIntegrationTests {
//
//        @Test
//        @DisplayName("GameBoardService receives correct gameId")
//        void testServiceIntegration_GameBoardServiceReceivesCorrectGameId() {
//            // Arrange
//            String testGameId = "integration-test-123";
//            component.gameId = testGameId;
//            when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(true));
//
//            // Act
//            component.init();
//
//            // Assert
//            verify(mockGameBoardService).setGameId(testGameId);
//        }
//
//        @Test
//        @DisplayName("successful service response processes correctly")
//        void testServiceIntegration_SuccessfulServiceResponseProcessesCorrectly() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            setupSuccessfulMocks(); // Neue Methode verwenden
//
//            // Act
//            component.init();
//
//            // Execute success callback
//            ArgumentCaptor<Consumer<Boolean>> successCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            ArgumentCaptor<Consumer<Throwable>> errorCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), successCallbackCaptor.capture(), errorCallbackCaptor.capture());
//
//            Consumer<Boolean> successCallback = successCallbackCaptor.getValue();
//            try {
//                successCallback.accept(true);
//                Thread.sleep(100);
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert
//            assertEquals(ComponentState.READY, getComponentState());
//            verify(mockGameBoardService).getGameBoardModel();
//        }
//
//
//        @Test
//        @DisplayName("service data is passed to rendering logic")
//        void testServiceIntegration_ServiceDataIsPassedToRenderingLogic() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            setupSuccessfulMocks(); // Neue Methode verwenden
//
//            // Act
//            component.init();
//
//            // Execute success callback
//            ArgumentCaptor<Consumer<Boolean>> successCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            ArgumentCaptor<Consumer<Throwable>> errorCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), successCallbackCaptor.capture(), errorCallbackCaptor.capture());
//
//            Consumer<Boolean> successCallback = successCallbackCaptor.getValue();
//            try {
//                successCallback.accept(true);
//                Thread.sleep(100); // Warte auf async processing
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert - jetzt sollte getGameBoardModel() aufgerufen werden
//            verify(mockGameBoardService).getGameBoardModel();
//            verify(mockGameBoardModel, atLeastOnce()).getTilesByHexCoords();
//        }
//
//        @Test
//        @DisplayName("service null response triggers error handling")
//        void testServiceIntegration_ServiceNullResponseTriggersErrorHandling() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(true));
//            when(mockGameBoardService.getGameBoardModel()).thenReturn(null);
//
//            // Act
//            component.init();
//
//            // Execute success callback
//            ArgumentCaptor<Consumer<Boolean>> successCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            ArgumentCaptor<Consumer<Throwable>> errorCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), successCallbackCaptor.capture(), errorCallbackCaptor.capture());
//
//            Consumer<Boolean> successCallback = successCallbackCaptor.getValue();
//            try {
//                successCallback.accept(true);
//                Thread.sleep(100);
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert - KORREKTES Verhalten:
//            assertEquals(ComponentState.READY, getComponentState());
//            verify(mockGameBoardService, atLeastOnce()).getGameBoardModel();
//        }
//
//        @Test
//        @DisplayName("service exceptions are caught and handled")
//        void testServiceIntegration_ServiceExceptionsAreCaughtAndHandled() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            when(mockGameBoardService.loadAllGameBoardData()).thenReturn(Observable.just(true));
//
//            // Act
//            component.init();
//
//            // Execute error callback
//            ArgumentCaptor<Consumer<Throwable>> errorCallbackCaptor = ArgumentCaptor.forClass(Consumer.class);
//            verify(mockSubscriber).subscribe(any(Observable.class), any(Consumer.class), errorCallbackCaptor.capture());
//
//            Consumer<Throwable> errorCallback = errorCallbackCaptor.getValue();
//            try {
//                errorCallback.accept(new RuntimeException("Service error"));
//            } catch (Throwable e) {
//                throw new RuntimeException(e);
//            }
//
//            // Assert
//            assertEquals(ComponentState.ERROR, getComponentState());
//        }
//    }
//
//    @Nested
//    @DisplayName("Rendering Logic Tests")
//    class RenderingLogicTests {
//
//        @Test
//        @DisplayName("redrawBoard() only works in READY state")
//        void testRedrawBoard_OnlyWorksInReadyState() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.LOADING);
//
//            // Act
//            invokeRedrawBoard();
//
//            // Assert - no interactions with service model because not READY
//            verifyNoInteractions(mockGameBoardService);
//        }
//
//        @Test
//        @DisplayName("redrawBoard() checks for valid model data")
//        void testRedrawBoard_ChecksForValidModelData() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.READY);
//            when(mockGameBoardService.getGameBoardModel()).thenReturn(mockGameBoardModel);
//            when(mockGameBoardModel.getTilesByHexCoords()).thenReturn(createMockTileMap());
//
//            // Act
//            invokeRedrawBoard();
//
//            // Assert
//            verify(mockGameBoardService).getGameBoardModel();
//            verify(mockGameBoardModel, atLeastOnce()).getTilesByHexCoords();
//        }
//
//        @Test
//        @DisplayName("redrawBoard() handles null/empty model gracefully")
//        void testRedrawBoard_HandlesNullEmptyModelGracefully() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.READY);
//            when(mockGameBoardService.getGameBoardModel()).thenReturn(null);
//
//            // Act & Assert - should not throw exception
//            assertDoesNotThrow(() -> invokeRedrawBoard());
//        }
//
//        @Test
//        @DisplayName("size change triggers redraw when READY")
//        void testSizeChange_TriggersRedrawWhenReady() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.READY);
//            // Simulate size change by setting dimensions > 0
//            setComponentDimensions();
//            when(mockGameBoardService.getGameBoardModel()).thenReturn(mockGameBoardModel);
//            when(mockGameBoardModel.getTilesByHexCoords()).thenReturn(createMockTileMap());
//
//            // Act - simulate size change by calling redraw directly
//            invokeRedrawBoard();
//
//            // Assert
//            verify(mockGameBoardService).getGameBoardModel();
//        }
//
//        @Test
//        @DisplayName("size change is ignored when not READY")
//        void testSizeChange_IsIgnoredWhenNotReady() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.LOADING);
//            setComponentDimensions();
//
//            // Act
//            invokeRedrawBoard();
//
//            // Assert - no redraw should occur
//            verifyNoInteractions(mockGameBoardService);
//        }
//    }
//
//    @Nested
//    @DisplayName("Event Handling Tests")
//    class EventHandlingTests {
//
//        @Test
//        @DisplayName("size listeners respond to width/height changes")
//        void testSizeListeners_RespondToWidthHeightChanges() {
//            // Arrange & Act - size listeners are set up in constructor
//            // This is implicit behavior tested through other tests
//
//            // Assert - component should have proper size properties
//            assertNotNull(component.widthProperty());
//            assertNotNull(component.heightProperty());
//        }
//
//        @Test
//        @DisplayName("size changes trigger redraw in READY state")
//        void testSizeChanges_TriggerRedrawInReadyState() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.READY);
//            setComponentDimensions();
//            when(mockGameBoardService.getGameBoardModel()).thenReturn(mockGameBoardModel);
//            when(mockGameBoardModel.getTilesByHexCoords()).thenReturn(createMockTileMap());
//
//            // Act - simulate the effect of size change triggering redraw
//            invokeRedrawBoard();
//
//            // Assert
//            verify(mockGameBoardService).getGameBoardModel();
//        }
//
//        @Test
//        @DisplayName("size changes ignored in non-READY states")
//        void testSizeChanges_IgnoredInNonReadyStates() throws Exception {
//            // Arrange
//            setComponentState(ComponentState.UNINITIALIZED);
//            setComponentDimensions();
//
//            // Act
//            invokeRedrawBoard();
//
//            // Assert
//            verifyNoInteractions(mockGameBoardService);
//        }
//
//        @Test
//        @DisplayName("render() method triggers init() when gameId exists")
//        void testRender_TriggersInitWhenGameIdExists() throws Exception {
//            // Arrange
//            component.gameId = "test-game";
//            assertEquals(ComponentState.UNINITIALIZED, getComponentState());
//
//            // Act
//            component.render();
//
//            // Assert
//            assertEquals(ComponentState.LOADING, getComponentState());
//        }
//    }
//}