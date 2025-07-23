package de.uniks.stp25.component;


import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.service.developmentCard.CardActionFactoryService;
import de.uniks.stp25.util.CardAction;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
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

     // ------ Injections ------ //
    @Inject
     InGameImageRepository inGameImageRepository;

    // ------ Fields ------ //
    private DevelopmentCard currentCard;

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

        CardActionFactoryService factory = new CardActionFactoryService();
        CardAction strategy = factory.getDevCard(currentCard.type());
        if (strategy != null) {
            strategy.execute();
        }
    }

    public void setCard(DevelopmentCard card) {

        this.currentCard = card;
        this.cardImage.setImage(inGameImageRepository.getDevCardsImages(card.type()));
    }

}
