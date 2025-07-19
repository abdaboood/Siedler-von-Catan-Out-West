package de.uniks.stp25.component;

import de.uniks.stp25.api.dto.DevelopmentCardDto;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;


@Component(view = "DevelopmentCard.fxml")
public class DevelopmentCardComponent extends StackPane implements ReusableItemComponent<DevelopmentCardDto> {
    // ------ fxml objects ------ //
    @FXML
    StackPane cardPane;
    @FXML
    Label cardType;
    @FXML
    ImageView cardImage;

    public StackPane inGamePane;
    public StackPane cardsScreenPane;

    // ------ SubComponents ------ //
    @Inject
    @SubComponent
    DevelopmentCardLargeViewComponent developmentCardLargeViewComponent;

    private DevelopmentCardDto currentCard;


    @Inject
    public DevelopmentCardComponent() {
    }


    @Override
    public void setItem(@NotNull DevelopmentCardDto item) {
        //todo set image
        this.cardType.setText(item.type());
        this.setCard(item);
    }

    public void setCard(DevelopmentCardDto card) {
        this.currentCard = card;
    }

    @FXML
    public void cardOnClicked() {
        developmentCardLargeViewComponent.cardsScreenPane = this.cardsScreenPane;
        developmentCardLargeViewComponent.inGamePane = this.inGamePane;
        developmentCardLargeViewComponent.setCard(this.currentCard);

        this.cardsScreenPane.setEffect(new BoxBlur(10, 10, 3));
        this.cardsScreenPane.setDisable(true);
        this.inGamePane.getChildren().add(developmentCardLargeViewComponent);
    }

    @OnDestroy
    public void onDestroy() {
        //todo
    }


}
