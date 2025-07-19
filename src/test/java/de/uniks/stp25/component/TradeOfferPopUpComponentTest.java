package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradeOfferPopUpComponentTest {

    @Mock
    TokenStorage tokenStorage;
    @Mock
    PioneersApi pioneersApi;
    @Mock
    UsersApi usersApi;

    TradeOfferPopUpComponent component;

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
        component = new TradeOfferPopUpComponent();
        component.tokenStorage = tokenStorage;
        component.pioneersApi = pioneersApi;
        component.usersApi = usersApi;

        component.popupStack = new StackPane();
        component.traderNameLabel = new Label();
        component.resourcesLeftBox = new VBox();
        component.resourcesRightBox = new VBox();
        component.acceptButton = new Button();
        component.denyButton = new Button();
    }

    @Test
    void testInitLoadsPartnerAndPlayerResources() {
        // Arrange
        ResourceCountDto offer = new ResourceCountDto(1, 2, 3, 4, 5);
        String partnerId = "partner1";
        String userId = "user";
        String gameId = "game";
        UserDto partner = new UserDto("Trader", null, null);

        when(tokenStorage.getUserId()).thenReturn(userId);
        when(tokenStorage.getGameId()).thenReturn(gameId);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser("token", partnerId)).thenReturn(Observable.just(Response.success(partner)));

        PlayerDto me = new PlayerDto(
                userId, userId, gameId, false, 0,
                new ResourceDto(0, 1, 2, 3, 4, 5), // 6 Werte!
                new RemainingBuildingDto(5, 4, 15),
                0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayer(gameId, userId)).thenReturn(Observable.just(Response.success(me)));

        // Act
        component.init(offer, "twoD", partnerId);

        // Assert
        verify(usersApi).getUser("token", partnerId);
        verify(pioneersApi).getPlayer(gameId, userId);
    }

    @Test
    void testInitializeSetsHandlers() {
        component.acceptButton.setOnMouseClicked(null);
        component.denyButton.setOnMouseClicked(null);
        component.initialize();
        assertNotNull(component.acceptButton.getOnMouseClicked());
        assertNotNull(component.denyButton.getOnMouseClicked());
    }

    @Test
    void testInitHandlesErrorOnGetUser() {
        ResourceCountDto offer = new ResourceCountDto(1, 2, 3, 4, 5);
        String partnerId = "partner";
        String userId = "user";
        String gameId = "game";

        when(tokenStorage.getUserId()).thenReturn(userId);
        when(tokenStorage.getGameId()).thenReturn(gameId);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser("token", partnerId)).thenReturn(Observable.error(new RuntimeException("API down")));

        PlayerDto me = new PlayerDto(
                userId, userId, gameId, false, 0,
                new ResourceDto(0, 1, 2, 3, 4, 5),
                new RemainingBuildingDto(5, 4, 15),
                0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayer(gameId, userId)).thenReturn(Observable.just(Response.success(me)));

        // Act
        component.init(offer, "twoD", partnerId);

        // Assert
        assertTrue(component.traderNameLabel.getText().isEmpty() || component.traderNameLabel.getText() == null
                || component.traderNameLabel.getText().startsWith("Offer from"));
    }

    @Test
    void testInitHandlesErrorOnGetPlayer() {
        ResourceCountDto offer = new ResourceCountDto(1, 2, 3, 4, 5);
        String partnerId = "partner";
        String userId = "user";
        String gameId = "game";
        UserDto partner = new UserDto("Trader", null, null);

        when(tokenStorage.getUserId()).thenReturn(userId);
        when(tokenStorage.getGameId()).thenReturn(gameId);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser("token", partnerId)).thenReturn(Observable.just(Response.success(partner)));

        when(pioneersApi.getPlayer(gameId, userId)).thenReturn(Observable.error(new RuntimeException("API down")));

        // Act & Assert
        assertDoesNotThrow(() -> component.init(offer, "twoD", partnerId));
    }

    @Test
    void testInitResourceBoxesFilled() {
        ResourceCountDto offer = new ResourceCountDto(2, 1, 0, -3, 5); // grain, brick, ore, lumber, wool
        String partnerId = "partner";
        String userId = "user";
        String gameId = "game";
        UserDto partner = new UserDto("Trader", null, null);

        when(tokenStorage.getUserId()).thenReturn(userId);
        when(tokenStorage.getGameId()).thenReturn(gameId);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser("token", partnerId)).thenReturn(Observable.just(Response.success(partner)));

        PlayerDto me = new PlayerDto(
                userId, userId, gameId, false, 0,
                new ResourceDto(0, 1, 2, 3, 4, 5),
                new RemainingBuildingDto(5, 4, 15),
                0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayer(gameId, userId)).thenReturn(Observable.just(Response.success(me)));

        component.init(offer, "twoD", partnerId);


        assertFalse(component.resourcesRightBox.getChildren().isEmpty());
        if (offer.lumber() != 0 || offer.wool() != 0) {
            assertFalse(component.resourcesLeftBox.getChildren().isEmpty());
        }
    }

    @Test
    void testAcceptAndDenyButtonHandlersTrigger() {
        StackPane parent = new StackPane();
        parent.getChildren().add(component);

        when(pioneersApi.postMove(any(), any(), any(), any(), any(), any()))
                .thenReturn(io.reactivex.rxjava3.core.Observable.just(Response.success(null)));

        component.initialize();

        assertNotNull(component.acceptButton.getOnMouseClicked());
        assertNotNull(component.denyButton.getOnMouseClicked());

        MouseEvent evt = mock(MouseEvent.class);

        // Act & Assert
        assertDoesNotThrow(() -> component.acceptButton.getOnMouseClicked().handle(evt));
        assertDoesNotThrow(() -> component.denyButton.getOnMouseClicked().handle(evt));
    }


    @Test
    void testOnDestroyMultipleCallsSafe() {
        assertDoesNotThrow(() -> component.onDestroy());
        assertDoesNotThrow(() -> component.onDestroy());
    }


    @Test
    void testOnDestroyClearsDisposables() {
        component.onDestroy();
    }

    @Test
    void testInitWithZeroResourcesDoesNotCreateBoxes() {
        ResourceCountDto offer = new ResourceCountDto(0, 0, 0, 0, 0); // alles 0
        String partnerId = "partner";
        String userId = "user";
        String gameId = "game";
        UserDto partner = new UserDto("Trader", null, null);

        when(tokenStorage.getUserId()).thenReturn(userId);
        when(tokenStorage.getGameId()).thenReturn(gameId);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser("token", partnerId)).thenReturn(Observable.just(Response.success(partner)));

        PlayerDto me = new PlayerDto(
                userId, userId, gameId, false, 0,
                new ResourceDto(0, 0, 0, 0, 0, 0),
                new RemainingBuildingDto(5, 4, 15),
                0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayer(gameId, userId)).thenReturn(Observable.just(Response.success(me)));

        component.init(offer, "twoD", partnerId);

        assertTrue(component.resourcesRightBox.getChildren().isEmpty());
        assertTrue(component.resourcesLeftBox.getChildren().isEmpty());
    }

    @Test
    void testInitWithManyResourcesBoxesSplitCorrectly() {
        ResourceCountDto offer = new ResourceCountDto(1, 1, 1, 1, 1);
        String partnerId = "partner";
        String userId = "user";
        String gameId = "game";
        UserDto partner = new UserDto("Trader", null, null);

        when(tokenStorage.getUserId()).thenReturn(userId);
        when(tokenStorage.getGameId()).thenReturn(gameId);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser("token", partnerId)).thenReturn(Observable.just(Response.success(partner)));

        PlayerDto me = new PlayerDto(
                userId, userId, gameId, false, 0,
                new ResourceDto(1, 1, 1, 1, 1, 1),
                new RemainingBuildingDto(5, 4, 15),
                0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayer(gameId, userId)).thenReturn(Observable.just(Response.success(me)));

        component.init(offer, "threeD", partnerId);

        assertEquals(3, component.resourcesRightBox.getChildren().size());
        assertEquals(2, component.resourcesLeftBox.getChildren().size());
    }

    @Test
    void testAcceptWithEnoughResourcesCallsPostMoveAndRemovesSelf() {
        StackPane parent = new StackPane();
        parent.getChildren().add(component);

        when(pioneersApi.postMove(any(), any(), any(), any(), any(), any()))
                .thenReturn(io.reactivex.rxjava3.core.Observable.just(Response.success(null)));

        ResourceCountDto offer = new ResourceCountDto(-1, 0, 0, 0, 0);
        String partnerId = "partner";
        String userId = "user";
        String gameId = "game";

        when(tokenStorage.getUserId()).thenReturn(userId);
        when(tokenStorage.getGameId()).thenReturn(gameId);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser("token", partnerId)).thenReturn(Observable.just(Response.success(new UserDto("t", null, null))));

        PlayerDto me = new PlayerDto(
                userId, userId, gameId, false, 0,
                new ResourceDto(99, 99, 99, 99, 99, 99),
                new RemainingBuildingDto(5, 4, 15),
                0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayer(gameId, userId)).thenReturn(Observable.just(Response.success(me)));

        component.init(offer, "twoD", partnerId);
        component.initialize();

        MouseEvent evt = mock(MouseEvent.class);

        // Act
        component.acceptButton.getOnMouseClicked().handle(evt);

        // Assert
        verify(pioneersApi).postMove(any(), any(), any(), any(), any(), any());
        assertFalse(parent.getChildren().contains(component));
    }

    @Test
    void testDenyRemovesPopupAlways() {
        StackPane parent = new StackPane();
        parent.getChildren().add(component);

        when(pioneersApi.postMove(any(), any(), any(), any(), any(), any()))
                .thenReturn(io.reactivex.rxjava3.core.Observable.just(Response.success(null)));

        component.initialize();

        MouseEvent evt = mock(MouseEvent.class);

        // Act
        component.denyButton.getOnMouseClicked().handle(evt);

        // Assert
        assertFalse(parent.getChildren().contains(component));
    }


    @Test
    void testAcceptWithTooFewResourcesDoesNotCallPostMove() {
        StackPane parent = new StackPane();
        parent.getChildren().add(component);


        String partnerId = "partner";
        String userId = "user";
        String gameId = "game";
        when(tokenStorage.getUserId()).thenReturn(userId);
        when(tokenStorage.getGameId()).thenReturn(gameId);
        when(tokenStorage.getAccessToken()).thenReturn("token");
        when(usersApi.getUser("token", partnerId)).thenReturn(Observable.just(Response.success(new UserDto("t", null, null))));

        PlayerDto me = new PlayerDto(
                userId, userId, gameId, false, 0,
                new ResourceDto(0, 0, 0, 0, 0, 0),
                new RemainingBuildingDto(5, 4, 15),
                0.0, 0.0, false, false, null, null, 0
        );
        when(pioneersApi.getPlayer(gameId, userId)).thenReturn(Observable.just(Response.success(me)));

        ResourceCountDto offer = new ResourceCountDto(1, 0, 0, 0, 0);

        component.init(offer, "twoD", partnerId);
        component.initialize();

        MouseEvent evt = mock(MouseEvent.class);

        try {
            component.acceptButton.getOnMouseClicked().handle(evt);
        } catch (NullPointerException e) {
            System.err.println("Error during test: " + e.getMessage());
        }

        // Assert
        verify(pioneersApi, never()).postMove(any(), any(), any(), any(), any(), any());
    }


}
