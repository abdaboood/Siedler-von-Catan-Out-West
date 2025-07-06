//package de.uniks.stp25.component;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.api.UsersApi;
//import de.uniks.stp25.service.AvatarService;
//import javafx.application.Platform;
//import javafx.beans.binding.DoubleBinding;
//import javafx.beans.property.DoubleProperty;
//import javafx.collections.FXCollections;
//import javafx.collections.ObservableList;
//import javafx.event.ActionEvent;
//import javafx.event.EventHandler;
//import javafx.scene.Node;
//import javafx.scene.control.Button;
//import javafx.scene.control.ScrollPane;
//import javafx.scene.image.Image;
//import javafx.scene.layout.FlowPane;
//import javafx.scene.layout.StackPane;
//import javafx.scene.layout.VBox;
//import javafx.util.Pair;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//
//import java.util.List;
//import java.util.Map;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicReference;
//import java.util.function.Consumer;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@SuppressWarnings("unchecked")
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//public class AvatarSelectorControllerTest {
//
//    @Mock
//    Button cancelButton;
//
//    @Mock
//    FlowPane avatarDisplayField;
//
//    @Mock
//    ScrollPane avatarScrollPane;
//
//    @Mock
//    UsersApi usersApi;
//
//    @Mock
//    App app;
//
//    @Mock
//    AvatarService avatarService;
//
//    @Mock
//    Subscriber subscriber;
//
//    @Mock
//    Consumer<Pair<String, Image>> selectThis;
//
//    @Mock
//    StackPane container;
//
//    @Mock
//    ActionEvent actionEvent;
//
//    @Mock
//    Image testImage1;
//
//    @Mock
//    Image testImage2;
//
//    @Mock
//    DoubleProperty widthProperty;
//
//    @Mock
//    DoubleBinding doubleBinding;
//
//    @Mock
//    DoubleProperty prefWrapLengthProperty;
//
//    @Mock
//    DoubleProperty prefWidthProperty;
//
//    @Mock
//    AvatarCardComponent avatarCardComponent;
//
//    // Manuelle Instanziierung statt @InjectMocks
//    private AvatarSelectorController avatarSelectorController;
//
//    private ObservableList<Node> containerChildren;
//    private List<Pair<String, Image>> testAvatars;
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
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//
//        // Manuelle Erstellung des Controllers
//        avatarSelectorController = new AvatarSelectorController();
//
//        // Abhängigkeiten manuell injizieren
//        avatarSelectorController.usersApi = usersApi;
//        avatarSelectorController.app = app;
//        avatarSelectorController.avatarService = avatarService;
//        avatarSelectorController.subscriber = subscriber;
//
//        // Setup test data
//        testAvatars = List.of(
//                new Pair<>("avatar1", testImage1),
//                new Pair<>("avatar2", testImage2)
//        );
//
//        containerChildren = FXCollections.observableArrayList();
//        ObservableList<Node> avatarDisplayChildren = FXCollections.observableArrayList();
//
//        // Setup mocks
//        when(container.getChildren()).thenReturn(containerChildren);
//        when(avatarDisplayField.getChildren()).thenReturn(avatarDisplayChildren);
//        when(avatarService.getAvatarURLs()).thenReturn(testAvatars);
//        when(app.initAndRender(anyString(), any(Map.class), any(Subscriber.class))).thenReturn(avatarCardComponent);
//
//        // Property mocks - fixed to return DoubleBinding
//        when(avatarScrollPane.widthProperty()).thenReturn(widthProperty);
//        when(widthProperty.subtract(20)).thenReturn(doubleBinding);
//        when(avatarDisplayField.prefWrapLengthProperty()).thenReturn(prefWrapLengthProperty);
//        when(avatarDisplayField.prefWidthProperty()).thenReturn(prefWidthProperty);
//
//        // Setup component fields
//        avatarSelectorController.cancelButton = cancelButton;
//        avatarSelectorController.avatarDisplayField = avatarDisplayField;
//        avatarSelectorController.avatarScrollPane = avatarScrollPane;
//        avatarSelectorController.selectThis = selectThis;
//        avatarSelectorController.container = container;
//    }
//
//    private void waitForPlatform() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(latch::countDown);
//        latch.await(1, TimeUnit.SECONDS);
//    }
//
//    @Test
//    @DisplayName("Test constructor")
//    void testConstructor() {
//        // Act
//        AvatarSelectorController controller = new AvatarSelectorController();
//
//        // Assert
//        assertNotNull(controller);
//        assertInstanceOf(VBox.class, controller);
//    }
//
//    @Test
//    @DisplayName("Test init method sets property bindings")
//    void testInitSetsPropertyBindings() throws InterruptedException {
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Assert
//        verify(prefWrapLengthProperty).bind(doubleBinding);
//        verify(prefWidthProperty).bind(doubleBinding);
//        verify(avatarScrollPane, times(2)).widthProperty(); // Called twice for both bindings
//        verify(widthProperty, times(2)).subtract(20);
//    }
//
//    @Test
//    @DisplayName("Test init method sets cancel button action")
//    void testInitSetsCancelButtonAction() throws InterruptedException {
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Assert
//        verify(cancelButton).setOnAction(any());
//    }
//
//    @Test
//    @DisplayName("Test init method creates avatar cards")
//    void testInitCreatesAvatarCards() throws InterruptedException {
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Assert
//        verify(avatarService).getAvatarURLs();
//        verify(app, times(2)).initAndRender(eq("/avatarCard"), any(Map.class), eq(subscriber));
//        verify(avatarDisplayField, times(2)).getChildren();
//    }
//
//    @Test
//    @DisplayName("Test init method with empty avatar list")
//    void testInitWithEmptyAvatarList() throws InterruptedException {
//        // Arrange
//        when(avatarService.getAvatarURLs()).thenReturn(List.of());
//
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Assert
//        verify(avatarService).getAvatarURLs();
//        verify(app, never()).initAndRender(anyString(), any(Map.class), any(Subscriber.class));
//    }
//
//    @Test
//    @DisplayName("Test cancel button functionality")
//    void testCancelButtonFunctionality() throws InterruptedException {
//        // Arrange
//        containerChildren.add(avatarSelectorController);
//        AtomicReference<EventHandler<ActionEvent>> capturedHandler = new AtomicReference<>();
//
//        doAnswer(invocation -> {
//            capturedHandler.set(invocation.getArgument(0));
//            return null;
//        }).when(cancelButton).setOnAction(any());
//
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Simulate button click
//        Platform.runLater(() -> capturedHandler.get().handle(actionEvent));
//        waitForPlatform();
//
//        // Assert
//        assertFalse(containerChildren.contains(avatarSelectorController));
//    }
//
//    @Test
//    @DisplayName("Test handleSelectAvatar calls selectThis consumer")
//    void testHandleSelectAvatarCallsConsumer() throws InterruptedException {
//        // Arrange
//        Pair<String, Image> selectedAvatar = new Pair<>("selected", testImage1);
//        AtomicReference<Pair<String, Image>> capturedAvatar = new AtomicReference<>();
//        avatarSelectorController.selectThis = capturedAvatar::set;
//        containerChildren.add(avatarSelectorController);
//
//        // Act
//        Platform.runLater(() -> avatarSelectorController.handleSelectAvatar(selectedAvatar));
//        waitForPlatform();
//
//        // Assert
//        assertEquals(selectedAvatar, capturedAvatar.get());
//        assertFalse(containerChildren.contains(avatarSelectorController));
//    }
//
//    @Test
//    @DisplayName("Test handleSelectAvatar with null selectThis")
//    void testHandleSelectAvatarWithNullSelectThis() throws InterruptedException {
//        // Arrange
//        Pair<String, Image> selectedAvatar = new Pair<>("selected", testImage1);
//        avatarSelectorController.selectThis = null;
//        containerChildren.add(avatarSelectorController);
//
//        // Act & Assert - should throw NullPointerException
//        Platform.runLater(() -> assertThrows(NullPointerException.class, () -> avatarSelectorController.handleSelectAvatar(selectedAvatar)));
//        waitForPlatform();
//    }
//
//    @Test
//    @DisplayName("Test init creates correct avatar card parameters")
//    void testInitCreatesCorrectAvatarCardParameters() throws InterruptedException {
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Assert - verify called for each avatar (we have 2 test avatars)
//        verify(app, times(2)).initAndRender(eq("/avatarCard"), argThat(map -> map.containsKey("avatarContainer") &&
//                map.containsKey("selectAvatar")), eq(subscriber));
//    }
//
//    @Test
//    @DisplayName("Test avatar card selectAvatar parameter functionality")
//    void testAvatarCardSelectAvatarParameter() throws InterruptedException {
//        // Arrange
//        AtomicReference<Consumer<Pair<String, Image>>> capturedConsumer = new AtomicReference<>();
//
//        when(app.initAndRender(anyString(), any(Map.class), any(Subscriber.class))).thenAnswer(invocation -> {
//            Map<String, Object> params = invocation.getArgument(1);
//            @SuppressWarnings("unchecked")
//            Consumer<Pair<String, Image>> consumer = (Consumer<Pair<String, Image>>) params.get("selectAvatar");
//            capturedConsumer.set(consumer);
//            return avatarCardComponent;
//        });
//
//        AtomicReference<Pair<String, Image>> selectedAvatar = new AtomicReference<>();
//        avatarSelectorController.selectThis = selectedAvatar::set;
//        containerChildren.add(avatarSelectorController);
//
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Simulate avatar selection
//        Pair<String, Image> testPair = new Pair<>("test", testImage1);
//        Platform.runLater(() -> capturedConsumer.get().accept(testPair));
//        waitForPlatform();
//
//        // Assert
//        assertEquals(testPair, selectedAvatar.get());
//        assertFalse(containerChildren.contains(avatarSelectorController));
//    }
//
//    @Test
//    @DisplayName("Test init with multiple avatars")
//    void testInitWithMultipleAvatars() throws InterruptedException {
//        // Arrange
//        List<Pair<String, Image>> manyAvatars = List.of(
//                new Pair<>("avatar1", testImage1),
//                new Pair<>("avatar2", testImage2),
//                new Pair<>("avatar3", testImage1),
//                new Pair<>("avatar4", testImage2)
//        );
//        when(avatarService.getAvatarURLs()).thenReturn(manyAvatars);
//
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Assert
//        verify(app, times(4)).initAndRender(eq("/avatarCard"), any(Map.class), eq(subscriber));
//    }
//
//    @Test
//    @DisplayName("Test handleSelectAvatar with different avatar types")
//    void testHandleSelectAvatarWithDifferentAvatarTypes() throws InterruptedException {
//        // Arrange
//        AtomicReference<Pair<String, Image>> capturedAvatar = new AtomicReference<>();
//        avatarSelectorController.selectThis = capturedAvatar::set;
//        containerChildren.add(avatarSelectorController);
//
//        // Test with first avatar
//        Pair<String, Image> avatar1 = new Pair<>("avatar1", testImage1);
//        Platform.runLater(() -> avatarSelectorController.handleSelectAvatar(avatar1));
//        waitForPlatform();
//        assertEquals(avatar1, capturedAvatar.get());
//
//        // Reset container
//        containerChildren.add(avatarSelectorController);
//
//        // Test with second avatar
//        Pair<String, Image> avatar2 = new Pair<>("avatar2", testImage2);
//        Platform.runLater(() -> avatarSelectorController.handleSelectAvatar(avatar2));
//        waitForPlatform();
//        assertEquals(avatar2, capturedAvatar.get());
//    }
//
//    @Test
//    @DisplayName("Test init when app.initAndRender returns null")
//    void testInitWhenAppInitAndRenderReturnsNull() throws InterruptedException {
//        // Arrange
//        when(app.initAndRender(anyString(), any(Map.class), any(Subscriber.class))).thenReturn(null);
//
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Assert - should not crash
//        verify(avatarService).getAvatarURLs();
//        verify(app, times(2)).initAndRender(eq("/avatarCard"), any(Map.class), eq(subscriber));
//    }
//
//    @Test
//    @DisplayName("Test cancel button when controller not in container")
//    void testCancelButtonWhenNotInContainer() throws InterruptedException {
//        // Arrange
//        assertTrue(containerChildren.isEmpty());
//        AtomicReference<EventHandler<ActionEvent>> capturedHandler = new AtomicReference<>();
//
//        doAnswer(invocation -> {
//            capturedHandler.set(invocation.getArgument(0));
//            return null;
//        }).when(cancelButton).setOnAction(any());
//
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Simulate button click when not in container
//        Platform.runLater(() -> capturedHandler.get().handle(actionEvent));
//        waitForPlatform();
//
//        // Assert - should not crash, container should remain empty
//        assertTrue(containerChildren.isEmpty());
//    }
//
//    @Test
//    @DisplayName("Test init sets up all components correctly")
//    void testInitSetsUpAllComponentsCorrectly() throws InterruptedException {
//        // Act
//        Platform.runLater(() -> avatarSelectorController.init());
//        waitForPlatform();
//
//        // Assert all main operations occurred
//        verify(prefWrapLengthProperty).bind(doubleBinding);
//        verify(prefWidthProperty).bind(doubleBinding);
//        verify(cancelButton).setOnAction(any());
//        verify(avatarService).getAvatarURLs();
//        verify(app, times(testAvatars.size())).initAndRender(eq("/avatarCard"), any(Map.class), eq(subscriber));
//    }
//}