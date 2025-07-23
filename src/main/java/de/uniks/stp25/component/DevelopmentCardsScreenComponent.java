package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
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

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "DevelopmentCardsScreen.fxml")
public class DevelopmentCardsScreenComponent extends StackPane {

    // ------ fxml objects ------ //
    public StackPane inGamePane;
    public ImageView inGameBackground;
    public VBox inGameContent;
    @FXML
    public ImageView exitButtonImage;
    @FXML
    public ImageView neededResourcesImage;
    @FXML
    public ImageView buyButtonImage;
    @FXML
    public ImageView devCardsScreenImage;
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
    InGameImageRepository inGameImageRepository;

    // ------ Observables ------ //
    public final ObservableList<DevelopmentCard> devCards = FXCollections.observableArrayList();

    // ------ Fields ------ //
    public PlayerDto currentPlayer;


    @Inject
    public DevelopmentCardsScreenComponent() {
    }

    @OnRender
    public void onRender() {

        // set exit button image by using the method from the InGameImageRepository
        this.exitButtonImage.setImage(inGameImageRepository.getDevCardsImages(BUTTON_EXIT_NAME));

        // Fill the list with development cards
        cardsList.setItems(devCards);
        // Show every development card in the list using the component provider
        cardsList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            DevelopmentCardComponent component = devCardComponentProvider.get();
            component.inGamePane = this.inGamePane;
            component.cardsScreenPane = this.rootPane;
            return component;
        }));

        if (devCards.isEmpty()) {
            // set the background if the player has any cards
            this.devCardsScreenImage.setImage(inGameImageRepository.getDevCardsImages(NO_DEV_CARDS_BACKGROUND_NAME));
        } else {
            // set the background if the player has no cards
            this.devCardsScreenImage.setImage(inGameImageRepository.getDevCardsImages(DEV_CARDS_BACKGROUND_NAME));
        }
    }

    @FXML
    public void exitButtonOnClicked() {
        // Reset the background and content effects
        this.inGameContent.setEffect(null);
        this.inGameContent.setDisable(false);
        this.inGameBackground.setEffect(null);
        // Remove this component from the in-game pane
        this.inGamePane.getChildren().remove(this);
    }

    @FXML
    public void buyCardButtonOnClicked() {

        // Avoid sending a request to buy a card to the server if the player does not have enough resources
        if (currentPlayer != null && !hasEnoughResources(currentPlayer)) {
            System.out.println("Player does not have enough resources to buy a card.");
            return;
        }

        // Post a request to buy a development card
        subscriber.subscribe(
                pioneersApi.postMove(
                        tokenStorage.getGameId(),
                        "build",
                        null,
                        null, null, null, "new"
                ),
                response -> {
                    if (response.isSuccessful()) {
                        // Fetch the updated player data after buying a card
                        subscriber.subscribe(
                                pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()),
                                playerResponse -> {
                                    if (playerResponse.isSuccessful() && playerResponse.body() != null) {
                                        if (playerResponse.body().developmentCards() != null && !playerResponse.body().developmentCards().isEmpty()) {
                                            // Update the current player with the response body
                                            currentPlayer = playerResponse.body();
                                            // Set the list of development cards to the response body
                                            devCards.setAll(playerResponse.body().developmentCards());
                                            // Update the background image if the player has one card or more
                                            this.devCardsScreenImage.setImage(inGameImageRepository.getDevCardsImages(DEV_CARDS_BACKGROUND_NAME));
                                            // Set the buy button image to deactivated if the player does not have enough resources after buying a card
                                            if (!hasEnoughResources(playerResponse.body())) {
                                                this.buyButtonImage.setImage(inGameImageRepository.getDevCardsImages(BUTTON_BUY_CARD_DEACTIVATED_NAME));
                                                this.buyCardButton.setDisable(true);
                                            }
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

    public boolean hasEnoughResources(PlayerDto player) {
        // Check if the player has at least 1 grain, 1 ore, and 1 wool
        return player.resources().grain() >= 1 &&
                player.resources().ore() >= 1 &&
                player.resources().wool() >= 1;
    }

    public void setBuyButtonImage(PlayerDto body) {
        if (hasEnoughResources(body)) {
            // Set the buy button image to active if the player has enough resources
            this.buyButtonImage.setImage(inGameImageRepository.getDevCardsImages(BUTTON_BUY_CARD_ACTIVE_NAME));
            this.buyCardButton.setDisable(false);
        } else {
            // Set the buy button image to deactivated if the player does not have enough resources
            this.buyButtonImage.setImage(inGameImageRepository.getDevCardsImages(BUTTON_BUY_CARD_DEACTIVATED_NAME));
            this.buyCardButton.setDisable(true);
        }
    }

    public void setPlayerAndBuyButtonImageAndStyle(PlayerDto body, String style) {
        currentPlayer = body;
        setBuyButtonImage(body);
        setResourcesImageStyle(style);
    }

    private void setResourcesImageStyle(String style) {
        this.neededResourcesImage.setImage(inGameImageRepository.getDevCardsScreenResourcesStyle(style));
    }

    @OnDestroy
    public void cleanup() {
        subscriber.dispose();
    }

}
