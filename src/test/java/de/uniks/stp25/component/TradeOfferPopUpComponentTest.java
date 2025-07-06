//package de.uniks.stp25.component;
//
//import de.uniks.stp25.api.PioneersApi;
//import de.uniks.stp25.api.UsersApi;
//import de.uniks.stp25.api.dto.ResourceDto;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.core.Observable;
//import javafx.application.Platform;

//import javafx.fxml.FXML;
//import javafx.scene.control.Button;
//import javafx.scene.control.Label;
//import javafx.scene.layout.StackPane;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.lenient;
//import static org.mockito.Mockito.verify;
//
//@ExtendWith(MockitoExtension.class)
//public class TradeOfferPopUpComponentTest {
//
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    PioneersApi pioneersApi;
//    @Mock
//    UsersApi usersApi;
//    @Mock
//    Subscriber subscriber;
//
//    private TradeOfferPopUpComponent controller;
//    private Button acceptButton;
//    private Button denyButton;
//    private Label traderNameLabel;
//    private Label tradeTitelLabel;
//    @FXML
//    TradeOfferPopUpComponent controller;
//    @FXML
//    Button acceptButton;
//    @FXML
//    Button denyButton;
//    @FXML
//    Label traderNameLabel;
//    @FXML
//    Label tradeTitelLabel;
//
//    @BeforeAll
//    public static void initToolkit() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException ignored) {
//        }
//    }
//
//    @BeforeEach
//    void setup() {
//        controller = new TradeOfferPopUpComponent();
//        controller.tokenStorage = tokenStorage;
//        controller.pioneersApi = pioneersApi;
//        controller.usersApi = usersApi;
//        controller.subscriber = subscriber;
//
//        // Lenient stubbing to avoid NPEs
//        lenient().when(pioneersApi.getPlayer(any(), any())).thenReturn(Observable.empty());
//        lenient().when(pioneersApi.postMove(any(), any(), any(), any(), any(), any())).thenReturn(Observable.empty());
//        lenient().when(usersApi.getUser(any(), any())).thenReturn(Observable.empty());
//
//        // Initialize FXML controls
//        acceptButton = new Button();
//        denyButton = new Button();
//        traderNameLabel = new Label();
//        tradeTitelLabel = new Label();
//        controller.acceptButton = acceptButton;
//        controller.denyButton = denyButton;
//        controller.traderNameLabel = traderNameLabel;
//        controller.tradeTitelLabel = tradeTitelLabel;
//        controller.resourcesToExchangeContainer = new javafx.scene.layout.VBox();
//    }
//
//    @Test
//    void initializeRegistersMouseHandlers() {
//        controller.initialize();
//        assertNotNull(acceptButton.getOnMouseClicked());
//        assertNotNull(denyButton.getOnMouseClicked());
//    }
//
//    @Test
//    void convertOfferedResourcesNegatesAllValues() {
//        ResourceDto offered = new ResourceDto(1, 2, 3, 4, 5, 6);
//        ResourceDto converted = controller.convertOfferedResources(offered);
//        assertEquals(-1, converted.unknown());
//        assertEquals(-2, converted.grain());
//        assertEquals(-3, converted.brick());
//        assertEquals(-4, converted.ore());
//        assertEquals(-5, converted.lumber());
//        assertEquals(-6, converted.wool());
//    }
//
//    @Test
//    void convertOfferedResourcesInvertsNegativeToPositive() {
//        ResourceDto offered = new ResourceDto(-1, -2, -3, -4, -5, -6);
//        ResourceDto converted = controller.convertOfferedResources(offered);
//        assertEquals(1, converted.unknown());
//        assertEquals(2, converted.grain());
//        assertEquals(3, converted.brick());
//        assertEquals(4, converted.ore());
//        assertEquals(5, converted.lumber());
//        assertEquals(6, converted.wool());
//    }
//
//    @Test
//    void convertOfferedResourcesZeroRemainsZero() {
//        ResourceDto offered = new ResourceDto(0, 0, 0, 0, 0, 0);
//        ResourceDto converted = controller.convertOfferedResources(offered);
//        assertEquals(0, converted.unknown());
//        assertEquals(0, converted.grain());
//        assertEquals(0, converted.brick());
//        assertEquals(0, converted.ore());
//        assertEquals(0, converted.lumber());
//        assertEquals(0, converted.wool());
//    }
//
//    @Test
//    void convertOfferedResourcesDoesNotMutateOriginal() {
//        ResourceDto offered = new ResourceDto(2, 3, 4, 5, 6, 7);
//        ResourceDto copy = new ResourceDto(
//                offered.unknown(), offered.grain(), offered.brick(),
//                offered.ore(), offered.lumber(), offered.wool());
//        ResourceDto converted = controller.convertOfferedResources(offered);
//        assertEquals(copy, offered);
//        assertNotSame(offered, converted);
//    }
//
//    @Test
//    void onAcceptButtonClickReturnsWhenMyResourcesNull() {
//        StackPane parent = new StackPane(controller);
//        controller.init(new ResourceDto(0, 0, 0, 0, 0, 0), "style", "partner");
//        controller.onAcceptButtonClick(null);
//        assertTrue(parent.getChildren().contains(controller));
//    }
//
//    @Test
//    void onAcceptButtonClickPostsMoveAndRemovesPopupWhenEnoughResources() {
//        controller.offeredResources = new ResourceDto(1, 1, 1, 1, 1, 1);
//        controller.myResources = new ResourceDto(2, 2, 2, 2, 2, 2);
//        controller.gameId = "game";
//        controller.userId = "user";
//        controller.partnerId = "partner";
//        StackPane parent = new StackPane(controller);
//        controller.onAcceptButtonClick(null);
//        verify(pioneersApi).postMove(eq("game"), any(), any(), any(), any(), eq("partner"));
//        Platform.runLater(() -> assertFalse(parent.getChildren().contains(controller)));
//    }
//
//    @Test
//    void onDenyButtonClickRemovesPopup() {
//        controller.offeredResources = new ResourceDto(0, 0, 0, 0, 0, 0);
//        controller.myResources = new ResourceDto(0, 0, 0, 0, 0, 0);
//        controller.gameId = "game";
//        controller.userId = "user";
//        controller.partnerId = "partner";
//        StackPane parent = new StackPane(controller);
//        controller.onDenyButtonClick(null);
//        Platform.runLater(() -> assertFalse(parent.getChildren().contains(controller)));
//    }
//
//    // new tests to boost coverage
//
//    @Test
//    void convertOfferedResourcesReturnsNewInstance() {
//        ResourceDto offered = new ResourceDto(4, 5, 6, 7, 8, 9);
//        ResourceDto converted = controller.convertOfferedResources(offered);
//        assertNotSame(offered, converted);
//    }
//
//    @Test
//    void convertOfferedResourcesRoundTripYieldsOriginal() {
//        ResourceDto original = new ResourceDto(3, -3, 0, 2, -2, 1);
//        ResourceDto roundTrip = controller.convertOfferedResources(
//                controller.convertOfferedResources(original));
//        assertEquals(original, roundTrip);
//    }
//
//
//}
