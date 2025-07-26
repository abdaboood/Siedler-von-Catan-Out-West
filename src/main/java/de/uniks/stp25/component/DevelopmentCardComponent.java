package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;


@Component(view = "DevelopmentCard.fxml")
public class DevelopmentCardComponent extends StackPane implements ReusableItemComponent<DevelopmentCard> {
    // ------ fxml objects ------ //
    @FXML
    StackPane cardPane;
    @FXML
    ImageView cardImage;
    @FXML
    StackPane lockedOverlay;
    public StackPane inGamePane;
    public StackPane cardsScreenPane;

    // ------ SubComponents ------ //
    //@Inject
    //@SubComponent
    //DevelopmentCardLargeViewComponent developmentCardLargeViewComponent;
    @Inject
    Provider<DevelopmentCardLargeViewComponent> devCardLargeViewProvider;

    // ------ Injections ------ //
    @Inject
    App app;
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

        if (card.locked()) {
            lockedOverlay.setVisible(true);
            cardPane.setDisable(true);
            cardPane.setOpacity(0.5);
        } else {
            lockedOverlay.setVisible(false);
            cardPane.setDisable(false);
            cardPane.setOpacity(1.0);
        }
    }

    @OnRender
    public void setCursor(){
        cardPane.setCursor(Cursor.HAND);
    }

    @FXML
    public void cardOnClicked() {
        if (currentCard == null) return;

        if (currentCard.locked()) {
            // Optional: Zeige Hinweis-Popover
            Label label = new Label("Diese Karte ist gesperrt und kann erst nächste Runde genutzt werden.");
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.TOP_CENTER);
            pop.setDetachable(false);
            pop.setAutoHide(true);
            pop.show(this.cardPane);
            return;
        }
        /*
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
        this.inGamePane.getChildren().add(developmentCardLargeViewComponent);*/
        DevelopmentCardLargeViewComponent largeView = app.initAndRender(devCardLargeViewProvider.get());
        largeView.cardsScreenPane = this.cardsScreenPane;
        largeView.inGamePane = this.inGamePane;
        largeView.setCard(this.currentCard);
        largeView.setupRender();
        this.cardsScreenPane.setEffect(new BoxBlur(10, 10, 3));
        this.cardsScreenPane.setDisable(true);
        this.inGamePane.getChildren().add(largeView);

    }
}
