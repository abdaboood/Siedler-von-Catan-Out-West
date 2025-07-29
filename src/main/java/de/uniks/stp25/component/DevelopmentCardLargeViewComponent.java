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
import javafx.scene.control.Label;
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

    @FXML
    public StackPane cardsScreenPane;
    @FXML
    public StackPane inGamePane;
    @FXML
    public ImageView exitButtonImage;
    @FXML
    public ImageView useButtonImage;
    @FXML
    public ImageView cardImage;

    @Inject
    InGameImageRepository inGameImageRepository;
    @Inject
    public CardActionFactoryService cardActionFactory;

    private DevelopmentCard currentCard;
    private final CompositeDisposable disposables = new CompositeDisposable();
    public Disposable errorDisposable;

    @Inject
    public DevelopmentCardLargeViewComponent() {
    }

    @OnRender
    public void setupRender() {
        if (currentCard == null) return;

        cardImage.setImage(inGameImageRepository.getDevCardsImages(currentCard.type()));

        if ("victory-point".equals(currentCard.type())) {
            useButtonImage.setOpacity(0.3);
        } else {
            useButtonImage.setOpacity(1.0);
        }

        exitButtonImage.setImage(inGameImageRepository.getDevCardsImages(BUTTON_EXIT_NAME));
        useButtonImage.setImage(inGameImageRepository.getDevCardsImages(BUTTON_USE_CARD_NAME));
    }

    @FXML
    public void exitButtonOnClicked() {
        cardsScreenPane.setEffect(null);
        cardsScreenPane.setDisable(false);
        inGamePane.getChildren().remove(this);
    }

    @FXML
    public void useCardButtonOnClicked() {
        if (currentCard == null) return;

        if ("victory-point".equals(currentCard.type())) {
            Label label = new Label("Victory Point cards are revealed automatically.");
            label.setTextFill(Color.BLACK);
            label.setStyle("-fx-font-size: 12px; -fx-padding: 5;");

            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setDetachable(false);
            pop.setAutoHide(true);
            pop.setHideOnEscape(true);
            pop.show(useButtonImage);

            return;
        }


        if (currentCard.locked()) {
            Label label = new Label("This card is locked and can be used starting next turn.");
            label.setTextFill(Color.BLACK);
            label.setStyle("-fx-font-size: 12px; -fx-padding: 5;");

            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setDetachable(false);
            pop.setAutoHide(true);
            pop.setHideOnEscape(true);
            pop.show(useButtonImage);
            return;
        }

        CardAction strategy = cardActionFactory.getDevCard(currentCard.type());
        if (strategy instanceof KnightCardService knightService) {
            knightService.setUsedCard(currentCard);
        }

        if (strategy != null) {
            strategy.execute();

            if (strategy.getErrorObserver() != null) {
                errorDisposable = strategy.getErrorObserver().subscribe(result -> Platform.runLater(() -> {
                    if (result != null && !result.isEmpty()) {
                        Label label = new Label("You can use this card in the next round");
                        //label.setTextFill(Color.RED);
                        label.getStyleClass().add("groupChat-Label");
                        PopOver pop = new PopOver(label);
                        pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                        if (useButtonImage.getScene() != null && useButtonImage.isVisible()) {
                            pop.show(useButtonImage);
                        }
                    } else {
                        DevelopmentCardsScreenComponent devScreen = findDevScreenComponent();
                        if (devScreen != null && !"victory-point".equals(currentCard.type())) {
                            devScreen.removeCard(currentCard);
                            devScreen.exit();
                        }

                        cardsScreenPane.setEffect(null);
                        cardsScreenPane.setDisable(false);
                        inGamePane.getChildren().remove(this);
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
            cardImage.setImage(inGameImageRepository.getDevCardsImages(card.type()));
        }
    }

    @OnDestroy
    public void onDestroy() {
        disposables.dispose();
    }
}

