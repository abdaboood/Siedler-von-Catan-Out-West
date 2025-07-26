package de.uniks.stp25.component;

import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;


@Component(view = "DevelopmentCard.fxml")
public class DevelopmentCardComponent extends StackPane implements ReusableItemComponent<DevelopmentCard> {
    // ------ fxml objects ------ //
    @FXML
    StackPane cardPane;
    @FXML
    ImageView cardImage;
    public StackPane inGamePane;
    public StackPane cardsScreenPane;

    // ------ SubComponents ------ //
    @Inject
    @SubComponent
    DevelopmentCardLargeViewComponent developmentCardLargeViewComponent;
    // ------ Injections ------ //
    @Inject
    InGameImageRepository inGameImageRepository;
    // ------ Fields ------ //
    private DevelopmentCard currentCard;


    @Inject
    public DevelopmentCardComponent() {
    }


    @Override
    public void setItem(@NotNull DevelopmentCard item) {
        this.cardImage.setImage(inGameImageRepository.getDevCardsImages(item.type()));
        this.setCard(item);
    }

    public void setCard(DevelopmentCard card) {
        this.currentCard = card;
    }

    @OnRender
    public void setCursor(){
        cardPane.setCursor(Cursor.HAND);
    }

    @FXML
    public void cardOnClicked() {
        // Pass the cards screen pane to the large view component
        developmentCardLargeViewComponent.cardsScreenPane = this.cardsScreenPane;
        // Pass the in-game pane to the large view component
        developmentCardLargeViewComponent.inGamePane = this.inGamePane;
        // Set the current card to the large view component
        developmentCardLargeViewComponent.setCard(this.currentCard);
        // Set the blur effect and disable the cards screen buttons
        this.cardsScreenPane.setEffect(new BoxBlur(10, 10, 3));
        this.cardsScreenPane.setDisable(true);
        // Add the large view component to the in-game pane
        this.inGamePane.getChildren().add(developmentCardLargeViewComponent);
    }
}
