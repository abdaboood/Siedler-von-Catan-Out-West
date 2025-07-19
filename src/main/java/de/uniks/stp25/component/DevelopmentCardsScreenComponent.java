package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;

@Component(view = "DevelopmentCardsScreen.fxml")
public class DevelopmentCardsScreenComponent extends StackPane {

    // ------ fxml objects ------ //
    public StackPane inGamePane;
    public ImageView inGameBackground;
    public VBox inGameContent;
    @FXML
    ListView<DevelopmentCard> cardsList;
    @FXML
    Button buyCardButton;
    @FXML
    StackPane rootPane;
    @FXML
    Button exitShowCardsScreenButton;

    // ------ Subcomponents ------ //
    @Inject
    Provider<DevelopmentCardComponent> devCardComponentProvider;

    // ------ Injections ------ //
    @Inject
    App app;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    UsersApi usersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    EventListener eventListener;
    @Inject
    InGameImageRepository inGameImageRepository;

    // ------ Observables ------ //
    public final ObservableList<DevelopmentCard> devCards = FXCollections.observableArrayList();

    @Inject
    public DevelopmentCardsScreenComponent() {
    }

    @OnRender
    public void onRender() {

        cardsList.setItems(devCards);
        cardsList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            DevelopmentCardComponent component = devCardComponentProvider.get();
            component.inGamePane = this.inGamePane;
            component.cardsScreenPane = this.rootPane;
            return component;
        }));
    }

    @FXML
    public void exitButtonOnClicked() {
        this.inGameContent.setEffect(null);
        this.inGameContent.setDisable(false);
        this.inGameBackground.setEffect(null);
        this.inGamePane.getChildren().remove(this);
    }

    @FXML
    public void buyCardButtonOnClicked() {
        subscriber.subscribe(
                pioneersApi.postMove(
                        tokenStorage.getGameId(),
                        "build",
                        null,
                        null, null, "684072366f72202b72406465", "new"
                ),
                response -> {
                    if (response.isSuccessful()) {
                        System.out.println("Card purchased successfully: " + response.body());
                        // Manual fetch after purchase
                        subscriber.subscribe(
                                pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()),
                                playerResponse -> {
                                    if (playerResponse.isSuccessful() && playerResponse.body() != null) {
                                        if (playerResponse.body().developmentCards() != null) {
                                            devCards.setAll(playerResponse.body().developmentCards());
                                            System.out.println(playerResponse.body().developmentCards());
                                        }
                                    }
                                },
                                err -> System.err.println("Error fetching cards: " + err.getMessage())
                        );
                    }
                },
                throwable -> System.err.println("Error during card purchase: " + throwable.getMessage())
        );
    }

    @OnDestroy
    public void cleanup() {
        subscriber.dispose();
    }


}
