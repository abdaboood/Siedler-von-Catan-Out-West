package de.uniks.stp25;


import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.component.GameMemberComponent;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxToolkit;
import retrofit2.Response;

import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class GameMemberComponentTest {
    @Mock
    PioneersApiService pioneersApiService;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    EventListener eventListener;

    GameMemberComponent gameMemberComponent = new GameMemberComponent();
    Member member = new Member(null, null, "gameId", "user", true);
    UserDto user = new UserDto("user", null, "password");

    Response<UserDto> mockResponse = Response.success(user);

    @BeforeAll
    public static void initJfxToolkit() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    @BeforeEach
    void setUp() {
        lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
        lenient().when(tokenStorage.getUserId()).thenReturn("userId");
        lenient().when(pioneersApiService.getUser(anyString(), anyString())).thenReturn(Observable.just(mockResponse));

        //insert mocks
        gameMemberComponent.pioneersApiService = this.pioneersApiService;
        gameMemberComponent.eventListener = this.eventListener;
        gameMemberComponent.tokenStorage = this.tokenStorage;
        gameMemberComponent.owner = false;
        gameMemberComponent.ownerId = "ownerId";
        gameMemberComponent.userId = "userId";
        gameMemberComponent.gameId = "gameId";

        //initialise fxml components
        gameMemberComponent.memberNameLabel = new Label();
        gameMemberComponent.memberReadyLabel = new Label();
        gameMemberComponent.kickButton = new Button("Kick");
        gameMemberComponent.avatarImageView = new ImageView();
        gameMemberComponent.container = new StackPane();
        gameMemberComponent.rootPane = new StackPane();
        gameMemberComponent.lobbyBox = new VBox();
    }

    @Test
    void initializationTest() {
        gameMemberComponent.setItem(member);

        try {
            FxToolkit.setupFixture(() -> {
                assertEquals("user", gameMemberComponent.memberNameLabel.getText());
                assertEquals("✔", gameMemberComponent.memberReadyLabel.getText());
                assertFalse(gameMemberComponent.kickButton.isVisible());
            });
        } catch (TimeoutException e) {
            throw new RuntimeException(e);
        }
    }

}
