package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeUserComponentTest {

    @Mock
    TokenStorage tokenStorage;
    @Mock
    InGameImageRepository imageRepository;
    @Mock
    UsersApi usersApi;
    @Mock
    PioneersApi pioneersApi;
    @Mock
    EventListener eventListener;
    @Mock
    Subscriber subscriber;
    @Mock
    Subscriber subscriber2;

    TradeUserComponent component;

    @BeforeAll
    static void setupJavaFx() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    void setUp() {
        component = new TradeUserComponent();
        component.tokenStorage = tokenStorage;
        component.imageRepository = imageRepository;
        component.usersApi = usersApi;
        component.pioneersApi = pioneersApi;
        component.eventListener = eventListener;
        component.subscriber = subscriber;
        component.subscriber2 = subscriber2;

        component.userAvatar = new ImageView();
        component.offerStatus = new ImageView();
        component.userNameText = new Text();
        component.userContainer = new javafx.scene.layout.StackPane();
    }

    @Test
    void testSetItemLoadsUserData() {
        PlayerDto player = new PlayerDto(
                "id",
                "userId",
                "gameId",
                false,
                0,
                new ResourceDto(0, 0, 0, 0, 0, 0),
                new RemainingBuildingDto(5, 4, 15),
                0.0, 0.0, false, false, null, null, 0
        );
        UserDto user = new UserDto("UserName", null, "pw");
        Response<UserDto> response = Response.success(user);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser(anyString(), eq(player.userId()))).thenReturn(Observable.just(response));

        component.setItem(player);

        verify(usersApi).getUser(anyString(), eq(player.userId()));
    }

    @Test
    void testAcceptOfferShowsSuccessPopOver() {
        ResourceCountDto offer = new ResourceCountDto(1, 2, 3, 4, 5);
        String partnerId = "partner";
        when(tokenStorage.getGameId()).thenReturn("gameId");
        when(pioneersApi.postMove(anyString(), eq("accept"), any(), any(), any(), anyString()))
                .thenReturn(Observable.just(Response.success(null)));

        component.userContainer = new javafx.scene.layout.StackPane();
        component.acceptOffer(offer, partnerId);

        verify(pioneersApi).postMove(eq("gameId"), eq("accept"), any(), any(), any(ResourceCountDto.class), eq(partnerId));
    }

    @Test
    void testRejectOfferShowsRejectedPopOver() {
        String partnerId = "partner";
        when(tokenStorage.getGameId()).thenReturn("gameId");
        when(pioneersApi.postMove(anyString(), eq("accept"), any(), any(), any(), anyString()))
                .thenReturn(Observable.just(Response.success(null)));

        component.userContainer = new javafx.scene.layout.StackPane();
        component.rejectOffer(partnerId);

        verify(pioneersApi).postMove(eq("gameId"), eq("accept"), any(), any(), any(ResourceCountDto.class), eq(partnerId));
    }

    @Test
    void testDestroyDisposesAll() {
        doNothing().when(subscriber).dispose();
        doNothing().when(subscriber2).dispose();

        component.destroy();

        verify(subscriber).dispose();
        verify(subscriber2).dispose();
    }

    @Test
    void testGetOfferInvertsResources() {
        ResourceCountDto offer = new ResourceCountDto(2, 3, 4, 5, 6);
        ResourceCountDto inverted = component.getOffer(offer);
        assertEquals(-3, inverted.brick());
        assertEquals(-2, inverted.grain());
        assertEquals(-4, inverted.ore());
        assertEquals(-5, inverted.lumber());
        assertEquals(-6, inverted.wool());
    }
}
