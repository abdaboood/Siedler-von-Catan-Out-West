package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.developmentCard.CardActionFactoryService;
import de.uniks.stp25.util.CardAction;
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
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

@Component(view = "DevelopmentCardsScreen.fxml")
public class DevelopmentCardsScreenComponent extends StackPane {

    // ------ fxml objects ------ //
    public StackPane inGamePane;
    public ImageView inGameBackground;
    public VBox inGameContent;
    @FXML
    public ListView<DevelopmentCard> cardsList;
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
    @Inject
    CardActionFactoryService cardActionFactory;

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
    public void removeCard(DevelopmentCard cardToRemove) {
        for (Iterator<DevelopmentCard> iterator = devCards.iterator(); iterator.hasNext(); ) {
            DevelopmentCard card = iterator.next();
            if (card.type().equals(cardToRemove.type())
                    && card.locked() == cardToRemove.locked()
                    && card.revealed() == cardToRemove.revealed()) {
                iterator.remove();
                break;
            }
        }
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
                        subscriber.subscribe(
                                pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()),
                                playerResponse -> {
                                    if (playerResponse.isSuccessful() && playerResponse.body() != null) {
                                        List<DevelopmentCard> cards = playerResponse.body().developmentCards();
                                        if (cards != null) {
                                            devCards.setAll(
                                                    cards.stream()
                                                            .filter(card ->
                                                                    "victory-point".equals(card.type()) || !card.revealed()
                                                            )
                                                            .collect(Collectors.toList())
                                            );

                                            // use victory point card right away
                                            for (DevelopmentCard card : cards) {
                                                if ("victory-point".equals(card.type()) && !card.revealed()) {
                                                    CardAction action = cardActionFactory.getDevCard("victory-point");
                                                    if (action != null) {
                                                        action.execute();
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                err -> System.err.println("Error: " + err.getMessage())
                        );
                    }
                },
                throwable -> System.err.println("Error: " + throwable.getMessage())
        );
    }

    public void exit() {
        inGamePane.getChildren().remove(this);
        this.inGameContent.setEffect(null);
        this.inGameContent.setDisable(false);
        this.inGameBackground.setEffect(null);
    }

    @OnDestroy
    public void cleanup() {
        subscriber.dispose();
    }


}
