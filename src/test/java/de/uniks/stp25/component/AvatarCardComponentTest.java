//package de.uniks.stp25.component;
//
//import javafx.application.Platform;
//import javafx.scene.image.Image;
//import javafx.scene.image.ImageView;
//import javafx.scene.input.MouseEvent;
//import javafx.scene.layout.VBox;
//import javafx.util.Pair;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicReference;
//import java.util.function.Consumer;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@SuppressWarnings("ALL")
//@ExtendWith(MockitoExtension.class)
//public class AvatarCardComponentTest {
//
//    @Mock(lenient = true)
//    ImageView avatarImage;
//
//    @Mock(lenient = true)
//    Image testImage;
//
//    @Mock(lenient = true)
//    Consumer<Pair<String, Image>> selectThis;
//
//    @Mock(lenient = true)
//    MouseEvent mouseEvent;
//
//    @InjectMocks
//    AvatarCardComponent avatarCardComponent;
//
//    private Pair<String, Image> testAvatarContainer;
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
//        testAvatarContainer = new Pair<>("test-avatar", testImage);
//        avatarCardComponent.avatarImage = avatarImage;
//        avatarCardComponent.avatarContainer = testAvatarContainer;
//        avatarCardComponent.selectThis = selectThis;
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
//        AvatarCardComponent component = new AvatarCardComponent();
//
//        // Assert
//        assertNotNull(component);
//        assertInstanceOf(VBox.class, component);
//    }
//
//    @Test
//    @DisplayName("Test setupRender sets image")
//    void testSetupRenderSetsImage() throws InterruptedException {
//        // Act
//        Platform.runLater(() -> avatarCardComponent.setupRender());
//        waitForPlatform();
//
//        // Assert
//        verify(avatarImage).setImage(testImage);
//    }
//
//    @Test
//    @DisplayName("Test setupRender sets mouse click handler")
//    void testSetupRenderSetsMouseClickHandler() throws InterruptedException {
//        // Arrange
//        AtomicReference<Pair<String, Image>> capturedPair = new AtomicReference<>();
//        Consumer<Pair<String, Image>> capturingConsumer = capturedPair::set;
//        avatarCardComponent.selectThis = capturingConsumer;
//
//        // Act
//        Platform.runLater(() -> {
//            avatarCardComponent.setupRender();
//            // Simulate mouse click by calling the handler directly
//            avatarCardComponent.getOnMouseClicked().handle(mouseEvent);
//        });
//        waitForPlatform();
//
//        // Assert
//        assertEquals(testAvatarContainer, capturedPair.get());
//    }
//
//    @Test
//    @DisplayName("Test setupRender with null image")
//    void testSetupRenderWithNullImage() throws InterruptedException {
//        // Arrange
//        avatarCardComponent.avatarContainer = new Pair<>("test", null);
//
//        // Act
//        Platform.runLater(() -> avatarCardComponent.setupRender());
//        waitForPlatform();
//
//        // Assert - should not crash, null should be passed to setImage
//        verify(avatarImage).setImage(null);
//    }
//
//    @Test
//    @DisplayName("Test setupRender with null container")
//    void testSetupRenderWithNullContainer() throws InterruptedException {
//        // Arrange
//        avatarCardComponent.avatarContainer = null;
//
//        // Act & Assert - should throw NullPointerException
//        Platform.runLater(() -> {
//            assertThrows(NullPointerException.class, () -> {
//                avatarCardComponent.setupRender();
//            });
//        });
//        waitForPlatform();
//    }
//
//    @Test
//    @DisplayName("Test mouse click calls consumer with correct parameters")
//    void testMouseClickCallsConsumer() throws InterruptedException {
//        // Arrange
//        String expectedKey = "avatar-123";
//        Image expectedImage = testImage;
//        Pair<String, Image> expectedPair = new Pair<>(expectedKey, expectedImage);
//        avatarCardComponent.avatarContainer = expectedPair;
//
//        AtomicReference<Pair<String, Image>> actualPair = new AtomicReference<>();
//        avatarCardComponent.selectThis = actualPair::set;
//
//        // Act
//        Platform.runLater(() -> {
//            avatarCardComponent.setupRender();
//            avatarCardComponent.getOnMouseClicked().handle(mouseEvent);
//        });
//        waitForPlatform();
//
//        // Assert
//        assertEquals(expectedKey, actualPair.get().getKey());
//        assertEquals(expectedImage, actualPair.get().getValue());
//    }
//
//    @Test
//    @DisplayName("Test multiple setupRender calls")
//    void testMultipleSetupRenderCalls() throws InterruptedException {
//        // Arrange
//        Image secondImage = mock(Image.class);
//        Pair<String, Image> secondContainer = new Pair<>("second-avatar", secondImage);
//
//        // Act - first call
//        Platform.runLater(() -> avatarCardComponent.setupRender());
//        waitForPlatform();
//
//        // Change container and call again
//        avatarCardComponent.avatarContainer = secondContainer;
//        Platform.runLater(() -> avatarCardComponent.setupRender());
//        waitForPlatform();
//
//        // Assert - should set the new image
//        verify(avatarImage).setImage(testImage); // first call
//        verify(avatarImage).setImage(secondImage); // second call
//    }
//
//    @Test
//    @DisplayName("Test consumer called with different avatar containers")
//    void testConsumerCalledWithDifferentContainers() throws InterruptedException {
//        // Arrange
//        AtomicReference<Pair<String, Image>> capturedPair = new AtomicReference<>();
//        avatarCardComponent.selectThis = capturedPair::set;
//
//        String firstKey = "first-avatar";
//        String secondKey = "second-avatar";
//        Image firstImage = mock(Image.class);
//        Image secondImage = mock(Image.class);
//
//        // Test first container
//        avatarCardComponent.avatarContainer = new Pair<>(firstKey, firstImage);
//        Platform.runLater(() -> {
//            avatarCardComponent.setupRender();
//            avatarCardComponent.getOnMouseClicked().handle(mouseEvent);
//        });
//        waitForPlatform();
//
//        assertEquals(firstKey, capturedPair.get().getKey());
//        assertEquals(firstImage, capturedPair.get().getValue());
//
//        // Test second container
//        avatarCardComponent.avatarContainer = new Pair<>(secondKey, secondImage);
//        Platform.runLater(() -> {
//            avatarCardComponent.setupRender();
//            avatarCardComponent.getOnMouseClicked().handle(mouseEvent);
//        });
//        waitForPlatform();
//
//        assertEquals(secondKey, capturedPair.get().getKey());
//        assertEquals(secondImage, capturedPair.get().getValue());
//    }
//
//    @Test
//    @DisplayName("Test setupRender with empty string key")
//    void testSetupRenderWithEmptyStringKey() throws InterruptedException {
//        // Arrange
//        Pair<String, Image> emptyKeyContainer = new Pair<>("", testImage);
//        avatarCardComponent.avatarContainer = emptyKeyContainer;
//
//        AtomicReference<Pair<String, Image>> capturedPair = new AtomicReference<>();
//        avatarCardComponent.selectThis = capturedPair::set;
//
//        // Act
//        Platform.runLater(() -> {
//            avatarCardComponent.setupRender();
//            avatarCardComponent.getOnMouseClicked().handle(mouseEvent);
//        });
//        waitForPlatform();
//
//        // Assert
//        assertEquals("", capturedPair.get().getKey());
//        assertEquals(testImage, capturedPair.get().getValue());
//    }
//}