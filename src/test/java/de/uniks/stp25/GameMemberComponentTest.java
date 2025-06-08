//package de.uniks.stp25;
//
//
//import de.uniks.stp25.api.PioneersApiService;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.Member;
//import de.uniks.stp25.api.dto.User;
//import de.uniks.stp25.component.GameMemberComponent;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.ws.EventListener;
//import io.reactivex.rxjava3.core.Observable;
//import javafx.application.Platform;
//import javafx.scene.control.Button;
//import javafx.scene.control.Label;
//import javafx.scene.image.ImageView;
//import javafx.scene.layout.StackPane;
//import javafx.scene.layout.VBox;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import retrofit2.Response;
//
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicReference;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.lenient;
//
//@ExtendWith(MockitoExtension.class)
//public class GameMemberComponentTest {
//    @Mock
//    PioneersApiService pioneersApiService;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    EventListener eventListener;
//
//    GameMemberComponent gameMemberComponent = new GameMemberComponent();
//    GameDto gameDto = new GameDto(null, null, "gameId", "game", "user", 2);
//    Member member = new Member(null, null, "gameId", "user", true);
//    User user = new User(null, null, "user1", "user1", "online", "password");
//    Response<User> mockResponse = Response.success(user);
//
//    @BeforeAll
//    public static void initJfxToolkit() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException e) {
//            e.printStackTrace();
//        }
//    }
//
//    @BeforeEach
//    void setUp() {
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
//        lenient().when(tokenStorage.getUserId()).thenReturn("userId");
//        lenient().when(pioneersApiService.getUser(anyString(), anyString())).thenReturn(Observable.just(mockResponse));
//
//        //insert mocks
//        gameMemberComponent.pioneersApiService = this.pioneersApiService;
//        gameMemberComponent.eventListener = this.eventListener;
//        gameMemberComponent.tokenStorage = this.tokenStorage;
//        gameMemberComponent.owner = false;
//        gameMemberComponent.userId = "userId";
//        gameMemberComponent.gameId = "gameId";
//        gameMemberComponent.gameDto = this.gameDto;
//
//        //initialise fxml components
//        gameMemberComponent.memberNameLabel = new Label();
//        gameMemberComponent.memberReadyLabel = new Label();
//        gameMemberComponent.kickButton = new Button("Kick");
//        gameMemberComponent.avatarImageView = new ImageView();
//        gameMemberComponent.container = new StackPane();
//        gameMemberComponent.rootPane = new StackPane();
//        gameMemberComponent.lobbyBox = new VBox();
//    }
//
//    @Test
//    void initializationTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        gameMemberComponent.setItem(member);
//
//        Platform.runLater(() -> {
//            try {
//                assertEquals("user1 (BOSS)", gameMemberComponent.memberNameLabel.getText());
//                assertEquals("✔", gameMemberComponent.memberReadyLabel.getText());
//                assertFalse(gameMemberComponent.kickButton.isVisible());
//            } catch (Throwable t) {
//                error.set(t);
//            } finally {
//                latch.countDown();
//            }
//        });
//
//        try {
//            assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//    }
//
//}
