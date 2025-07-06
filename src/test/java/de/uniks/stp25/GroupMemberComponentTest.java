//package de.uniks.stp25;
//
//import de.uniks.stp25.api.GameMembersApi;
//import de.uniks.stp25.api.UsersApi;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import de.uniks.stp25.api.dto.Member;
//import de.uniks.stp25.api.dto.UserDto;
//import de.uniks.stp25.component.GroupMemberComponent;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.ws.EventListener;
//import io.reactivex.rxjava3.core.Observable;
//import javafx.application.Platform;
//import javafx.scene.control.Button;
//import javafx.scene.control.Label;
//import javafx.scene.image.ImageView;
//import javafx.scene.layout.AnchorPane;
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
//import static org.junit.jupiter.api.Assertions.fail;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.lenient;
//
//@ExtendWith(MockitoExtension.class)
//public class GroupMemberComponentTest {
//
//    @Mock
//    UsersApi usersApi;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    EventListener eventListener;
//    @Mock
//    GameMembersApi gameMembersApi;
//
//    //todo hier fuer api v3 gamesettingsDto/boolean values hinzugefuegt ,immer false
//    GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//    boolean dummyBoolean = false;
//
//
//    GroupMemberComponent groupMemberComponent = new GroupMemberComponent();
//    Member member = new Member(null, null, "gameId", "user", true, "#ff0000",dummyBoolean);
//    UserDto user = new UserDto("user", null, "password");
//    Response<Member> mockMemberResponse = Response.success(member);
//
//    Response<UserDto> mockResponse = Response.success(user);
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
//        lenient().when(gameMembersApi.getMember(anyString(),anyString(),anyString())).thenReturn(Observable.just(mockMemberResponse));
//        String accessToken = anyString();
//        String userId = anyString();
//        lenient().when(usersApi.getUser(accessToken, userId)).thenReturn(Observable.just(mockResponse));
//
//        //insert mocks
//        groupMemberComponent.eventListener = this.eventListener;
//        groupMemberComponent.tokenStorage = this.tokenStorage;
//        groupMemberComponent.usersApi = this.usersApi;
//        groupMemberComponent.gameMembersApi = this.gameMembersApi;
//        groupMemberComponent.owner = false;
//        groupMemberComponent.ownerId = "ownerId";
//        groupMemberComponent.userId = "userId";
//        groupMemberComponent.gameId = "gameId";
//
//
//        //initialise fxml components
//        groupMemberComponent.memberNameLabel = new Label();
//        groupMemberComponent.memberReadyLabel = new Label();
//        groupMemberComponent.kickBoot = new ImageView("de/uniks/stp25/icons/cowboy.png");
//        groupMemberComponent.avatarImageView = new ImageView();
//        groupMemberComponent.container = new StackPane();
//        groupMemberComponent.rootPane = new StackPane();
//        groupMemberComponent.lobbyBox = new VBox();
//        groupMemberComponent.kickLabel = new Label();
//        groupMemberComponent.memberContainer = new AnchorPane();
//    }
//
//    @Test
//    void initializationTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        groupMemberComponent.setItem(member);
//
//        Platform.runLater(() -> {
//            try {
//                assertEquals("user", groupMemberComponent.memberNameLabel.getText());
//                assertEquals("Ready", groupMemberComponent.memberReadyLabel.getText());
//                assertFalse(groupMemberComponent.kickBoot.isVisible());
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
//    }
//}
