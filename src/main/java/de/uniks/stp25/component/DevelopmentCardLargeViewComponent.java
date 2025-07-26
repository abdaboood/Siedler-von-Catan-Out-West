package de.uniks.stp25.component;


import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.service.developmentCard.CardActionFactoryService;
import de.uniks.stp25.service.developmentCard.KnightCardService;
import de.uniks.stp25.util.CardAction;
import de.uniks.stp25.util.InGameImageRepository;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "DevelopmentCardLargeView.fxml")
public class DevelopmentCardLargeViewComponent extends StackPane {

    // ------ fxml objects ------ //
    @FXML
    public StackPane cardsScreenPane;
    @FXML
    public StackPane inGamePane;
    @FXML
    public ImageView exitButtonImage;
    @FXML
    ImageView useButtonImage;
    @FXML
    public Button exitButton;
    @FXML
    ImageView cardImage;
    @FXML
    public Button useCardButton;

    // ------ Injections ------ //
    
    @Inject
    InGameImageRepository inGameImageRepository;
    @Inject
    public CardActionFactoryService cardActionFactory;

    // ------ Fields ------ //

    private DevelopmentCard currentCard;

    private final CompositeDisposable disposables = new CompositeDisposable();
    public Disposable errorDisposable;

    @Inject
    public DevelopmentCardLargeViewComponent() {
    }

    @OnRender
    public void setupRender() {

        if (currentCard == null) {
            return;
        }

        Image image = inGameImageRepository.getDevCardsImages(currentCard.type());
        cardImage.setImage(image);

        if ("victory-point".equals(currentCard.type())) {
            useCardButton.setDisable(true);
        } else {
            useCardButton.setDisable(false);
        }

        // Set image for the exit button
        this.exitButtonImage.setImage(inGameImageRepository.getDevCardsImages(BUTTON_EXIT_NAME));
        // Set image for the use card button
        this.useButtonImage.setImage(inGameImageRepository.getDevCardsImages(BUTTON_USE_CARD_NAME));
    }

    @FXML
    public void exitButtonOnClicked() {
        // Remove the blur effect and re-enable the cards screen buttons
        this.cardsScreenPane.setEffect(null);
        this.cardsScreenPane.setDisable(false);
        // Remove this component from the in-game pane
        this.inGamePane.getChildren().remove(this);
    }

    @FXML
    public void useCardButtonOnClicked() {
        if (currentCard == null) return;
        if (currentCard.locked()) {
            String message;
            if ("victory-point".equals(currentCard.type())) {
                message = "Victory Point cards are revealed automatically.";
            } else {
                message = "This card is locked and can be used starting next turn.";
            }

            // show PopOver
            Label label = new Label(message);
            label.setTextFill(Color.BLACK);
            label.setStyle("-fx-font-size: 12px; -fx-padding: 5;");

            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setDetachable(false);
            pop.setAutoHide(true);
            pop.setHideOnEscape(true);
            pop.show(useCardButton);

            return;
        }


        CardAction strategy = cardActionFactory.getDevCard(currentCard.type());
        if (strategy instanceof KnightCardService knightService) {
            knightService.setUsedCard(currentCard);
        }
        if (strategy != null) {
            strategy.execute();
            // show user the error
            if (strategy.getErrorObserver() != null) {
                errorDisposable = strategy.getErrorObserver().subscribe(result -> Platform.runLater(() -> {
                    if (result != null && !result.isEmpty()) {
                        Label label = new Label(result);
                        label.setTextFill(Color.RED);
                        PopOver pop = new PopOver(label);
                        pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                        if (useCardButton.getScene() != null && useCardButton.isVisible()) {
                            Platform.runLater(() -> pop.show(useCardButton));
                        }
                    } else {
                        DevelopmentCardsScreenComponent devScreen = findDevScreenComponent();
                        if (devScreen != null) {
                            if (!"victory-point".equals(currentCard.type())) {
                                devScreen.removeCard(currentCard);
                            }
                            devScreen.exit();
                        }
                        // if execute was successful then close window
                        this.cardsScreenPane.setEffect(null);
                        this.cardsScreenPane.setDisable(false);
                        this.inGamePane.getChildren().remove(this);
                    }
                }));
                disposables.add(errorDisposable);
            }
        }
    }
    private DevelopmentCardsScreenComponent findDevScreenComponent() {
        for (Node node : inGamePane.getChildren()) {
            if (node instanceof DevelopmentCardsScreenComponent screen) {
                return screen;
            }
        }
        return null;
    }

    public void setCard(DevelopmentCard card) {

        this.currentCard = card;
        if (cardImage != null) {
            Image image = inGameImageRepository.getDevCardsImages(card.type());
            cardImage.setImage(image);
        }
        this.cardImage.setImage(inGameImageRepository.getDevCardsImages(card.type()));
    }

    @OnDestroy
    public void onDestroy() {
        disposables.dispose();
    }
}
