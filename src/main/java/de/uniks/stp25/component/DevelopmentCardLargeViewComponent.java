package de.uniks.stp25.component;


import de.uniks.stp25.api.dto.DevelopmentCardDto;
import de.uniks.stp25.service.developmentCard.CardActionFactoryService;
import de.uniks.stp25.util.CardAction;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Component(view = "DevelopmentCardLargeView.fxml")
public class DevelopmentCardLargeViewComponent extends StackPane {
    public StackPane cardsScreenPane;
    public StackPane inGamePane;
    @FXML
    Button exitButton;
    @FXML
    ImageView cardImage;
    @FXML
    Button useCardButton;

    private DevelopmentCardDto currentCard;


    @Inject
    public DevelopmentCardLargeViewComponent() {
    }

    @OnRender
    public void setupRender() {
        //todo set image
    }

    @FXML
    public void exitButtonOnClicked() {
        this.cardsScreenPane.setEffect(null);
        this.cardsScreenPane.setDisable(false);
        this.inGamePane.getChildren().remove(this);
    }

    @FXML
    public void useCardButtonOnClicked() {
        // todo use card
        if (currentCard == null) return;

        CardActionFactoryService factory = new CardActionFactoryService();
        CardAction strategy = factory.getDevCard(currentCard.type());
        if (strategy != null) {
            strategy.execute();
        }
    }

    public void setCard(DevelopmentCardDto card) {
        this.currentCard = card;
    }

}
