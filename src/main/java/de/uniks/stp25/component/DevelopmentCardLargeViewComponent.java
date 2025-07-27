package de.uniks.stp25.component;


import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.service.developmentCard.CardActionFactoryService;
import de.uniks.stp25.util.CardAction;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import javax.inject.Inject;

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "DevelopmentCardLargeView.fxml")
public class DevelopmentCardLargeViewComponent extends StackPane {

    // ------ fxml objects ------ //
    public StackPane cardsScreenPane;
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

    @Inject
    public CardActionFactoryService cardActionFactory;
     // ------ Injections ------ //
    @Inject
     InGameImageRepository inGameImageRepository;

    // ------ Fields ------ //
    private DevelopmentCard currentCard;

    private final CompositeDisposable disposables = new CompositeDisposable();
    public Disposable errorDisposable;

    @Inject
    public DevelopmentCardLargeViewComponent() {
    }

    @OnRender
    public void setupRender() {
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

        CardAction strategy = cardActionFactory.getDevCard(currentCard.type());
        if (strategy != null) {
            strategy.execute();
            // show user the error
            if (strategy.getErrorObserver() != null) {
                errorDisposable = strategy.getErrorObserver().subscribe(result -> Platform.runLater(() -> {
                    if (result != null && !result.isEmpty()) {
                        Label label = new Label("You can use this card in the next round");
                        //label.setTextFill(Color.RED);
                        label.getStyleClass().add("groupChat-Label");
                        PopOver pop = new PopOver(label);
                        pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                        pop.show(useCardButton);
                    } else {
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

    public void setCard(DevelopmentCard card) {

        this.currentCard = card;
        this.cardImage.setImage(inGameImageRepository.getDevCardsImages(card.type()));
    }

    @OnDestroy
    public void onDestroy() {
        disposables.dispose();
    }
}
