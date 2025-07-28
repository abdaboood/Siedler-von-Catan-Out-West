package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.api.dto.ExpectedMoveDto;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.developmentCard.CardActionFactoryService;
import de.uniks.stp25.util.CardAction;
import de.uniks.stp25.util.InGameImageRepository;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.controlsfx.control.PopOver;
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

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "DevelopmentCardsScreen.fxml")
public class DevelopmentCardsScreenComponent extends StackPane {

    // ------ fxml objects ------ //
    @FXML
    public StackPane inGamePane;
    @FXML
    public ImageView inGameBackground;
    @FXML
    public VBox inGameContent;
    @FXML
    public ListView<DevelopmentCard> cardsList;
    public ImageView exitButtonImage;
    @FXML
    public ImageView neededResourcesImage;
    @FXML
    public ImageView buyButtonImage;
    @FXML
    public ImageView devCardsScreenImage;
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
    @Inject
    CardActionFactoryService cardActionFactory;

    // ------ Observables ------ //
    public final ObservableList<DevelopmentCard> devCards = FXCollections.observableArrayList();

    // ------ Fields ------ //
    public PlayerDto currentPlayer;
    private boolean canBuy = true;

    // ------ Disposables ------ //
    private final CompositeDisposable disposables = new CompositeDisposable();


    @Inject
    public DevelopmentCardsScreenComponent() {
        this.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(this::refreshCardsFromServer);
            }
        });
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
        canBuy = true;

        disposables.add(pioneersApi.getState(tokenStorage.getGameId()).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                List<ExpectedMoveDto> moves = response.body().expectedMoves();
                if (!moves.isEmpty()) {
                    ExpectedMoveDto nextMove = moves.getFirst();
                    String currentMoveUserId = nextMove.players().getFirst();
                    if (currentMoveUserId != null && !currentMoveUserId.equals(tokenStorage.getUserId())) {
                        // If it's not the player's turn, show an error message
                        canBuy = false;
                        Platform.runLater(() -> showPopOver("It is not your turn!"));
                    } else if (currentMoveUserId != null && currentMoveUserId.equals(tokenStorage.getUserId()) && !nextMove.action().equals("build")) {
                        // If it's the player's turn and the action is not "build", show an error message
                        canBuy = false;
                        Platform.runLater(() -> showPopOver("You cannot buy a card right now!"));
                    }
                } else {
                    // If there are no expected moves, show an error message
                    Platform.runLater(() -> showPopOver("No expected moves found!"));
                }
            } else if (!response.isSuccessful()) {
                // If the response is not successful, show an error message
                canBuy = false;
                Platform.runLater(() -> showPopOver("Failed to click button: " + response.message()));
            }
        }));
        // Avoid sending a request to buy a card to the server if the player does not have enough resources
        if ((currentPlayer != null && !hasEnoughResources(currentPlayer)) || !canBuy) {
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
                        System.out.println("Card purchased successfully: " + response.body());

                        // Fetch the updated player data after buying a card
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
                                        if (playerResponse.body().developmentCards() != null && !playerResponse.body().developmentCards().isEmpty()) {
                                            // Update the current player with the response body
                                            currentPlayer = playerResponse.body();
                                            // Set the list of development cards to the response body
                                            devCards.setAll(
                                                    playerResponse.body().developmentCards().stream()
                                                            .filter(card -> "victory-point".equals(card.type()) || !card.revealed())
                                                            .collect(Collectors.toList())
                                            );
                                            // Update the background image if the player has one card or more
                                            this.devCardsScreenImage.setImage(inGameImageRepository
                                                    .getDevCardsImages(DEV_CARDS_BACKGROUND_NAME));
                                            // Set the buy button image to deactivated if the player does not have
                                            // enough resources after buying a card
                                            if (!hasEnoughResources(playerResponse.body())) {
                                                this.buyButtonImage.setImage(inGameImageRepository
                                                        .getDevCardsImages(BUTTON_BUY_CARD_DEACTIVATED_NAME));
                                                this.buyCardButton.setDisable(true);
                                            }
                                        }
                                    }
                                }});
                    } else {
                        // Show an error message if the purchase was not successful
                        Platform.runLater(() -> showPopOver("Failed to buy a card"));
                    }
                }
        );
    }

    public void exit() {
        inGamePane.getChildren().remove(this);
        this.inGameContent.setEffect(null);
        this.inGameContent.setDisable(false);
        this.inGameBackground.setEffect(null);
    }
    private void refreshCardsFromServer() {
        subscriber.subscribe(
                pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()),
                response -> {
                    if (response.isSuccessful() && response.body() != null) {
                        currentPlayer = response.body();
                        devCards.setAll(
                                response.body().developmentCards().stream()
                                        .filter(card -> "victory-point".equals(card.type()) || !card.revealed())
                                        .collect(Collectors.toList())
                        );
                        setBuyButtonImage(currentPlayer);
                        if (devCards.isEmpty()) {
                            this.devCardsScreenImage.setImage(inGameImageRepository.getDevCardsImages(NO_DEV_CARDS_BACKGROUND_NAME));
                        } else {
                            this.devCardsScreenImage.setImage(inGameImageRepository.getDevCardsImages(DEV_CARDS_BACKGROUND_NAME));
                        }
                    }
                }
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
            this.buyButtonImage.setImage(inGameImageRepository
                    .getDevCardsImages(BUTTON_BUY_CARD_ACTIVE_NAME));
            this.buyCardButton.setDisable(false);
        } else {
            // Set the buy button image to deactivated if the player does not have enough resources
            this.buyButtonImage.setImage(inGameImageRepository
                    .getDevCardsImages(BUTTON_BUY_CARD_DEACTIVATED_NAME));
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

    private void showPopOver(String message) {
        Label content = new Label(message);
        content.setStyle("-fx-font-family: 'Ravie'; -fx-font-size: 10px; -fx-text-fill: red;");

        PopOver popOver = new PopOver(content);
        popOver.setDetachable(false);
        popOver.setArrowLocation(PopOver.ArrowLocation.BOTTOM_CENTER);
        popOver.setAutoHide(true);

        popOver.show(buyCardButton);

        PauseTransition delay = new PauseTransition(Duration.seconds(2));
        delay.setOnFinished(e -> popOver.hide());
        delay.play();
    }
    @OnDestroy
    public void cleanup() {
        if (subscriber != null) {
            subscriber.dispose();
        }
        if (disposables != null) {
            disposables.dispose();
        }
    }

}
