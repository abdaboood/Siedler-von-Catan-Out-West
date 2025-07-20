package de.uniks.stp25.component;

import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.util.WaitForAsyncUtils;
import retrofit2.Response;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RankedPlayerComponentTest {

    @Mock
    UsersApi usersApi;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    InGameImageRepository imageRepo;
    @Spy
    Subscriber subscriber;

    RankedPlayerComponent component;

    PlayerDto player = new PlayerDto("game_id", "userId", "green", true, 5, null, null, 2, 1, false, false, null, null, 0);


    @BeforeAll
    public static void initFX() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    void setUp() {
        component = new RankedPlayerComponent();
        component.usersApi = usersApi;
        component.tokenStorage = tokenStorage;
        component.inGameImageRepository = imageRepo;
        component.subscriber = subscriber;

        component.playerRankingNumber = new Label();
        component.playerContainer = new HBox();
        component.playerAvatar = new ImageView();
        component.playerName = new Label();
        component.trophy1 = new ImageView();
        component.trophy2 = new ImageView();
        component.playerFinalPoints = new Label();
    }

    @Test
    void setItem_ShouldDisplayRankAndPoints() {
        component.playerRanks = Map.of(player, 1);

        UserDto user = new UserDto("Alice", "avatar1", "1234");
        Response<UserDto> response = Response.success(user);
        lenient().when(usersApi.getUser(any(), eq("userId"))).thenReturn(io.reactivex.rxjava3.core.Observable.just(response));

        component.setItem(player);

        WaitForAsyncUtils.waitForFxEvents();

        assertEquals("1.", component.playerRankingNumber.getText());
        assertEquals("2", component.playerFinalPoints.getText());
        assertEquals("-fx-background-color: green", component.playerContainer.getStyle());

        // Check trophy visibility
        assertTrue(component.trophy1.isVisible());
        assertTrue(component.trophy2.isVisible());
    }

    @Test
    void setItem_ShouldHideTrophiesForOtherRanks() {
        component.playerRanks = Map.of(player, 2);
        UserDto user = new UserDto("Alice", "avatar1", "1234");
        Response<UserDto> response = Response.success(user);
        lenient().when(usersApi.getUser(any(), eq("userId"))).thenReturn(io.reactivex.rxjava3.core.Observable.just(response));


        component.setItem(player);

        WaitForAsyncUtils.waitForFxEvents();

        assertFalse(component.trophy1.isVisible());
        assertFalse(component.trophy2.isVisible());
    }

    @Test
    void setItem_ShouldFallbackToDefaultAvatarOnError() {
        Response<UserDto> failedResponse = Response.error(500, okhttp3.ResponseBody.create(null, ""));
        when(usersApi.getUser(any(), eq("userId"))).thenReturn(io.reactivex.rxjava3.core.Observable.just(failedResponse));


        component.playerRanks = Map.of(player, 1);

        component.setItem(player);

        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(imageRepo.DEFAULT, component.playerAvatar.getImage());
    }

    @Test
    void destroy_ShouldDisposeSubscriber() {
        component.onDestroy();
        verify(subscriber).dispose();
    }

}
