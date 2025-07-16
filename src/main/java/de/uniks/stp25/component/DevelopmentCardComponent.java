package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;


@Component(view = "DevelopmentCard.fxml")
public class DevelopmentCardComponent extends StackPane {
    // ------ fxml objects ------ //
    @FXML
    StackPane cardPane;
    @FXML
    ImageView cardImage;

    public StackPane inGamePane;
    public StackPane cardsScreenPane;

    // ------ Injections ------ //
    @Inject
    @SubComponent
    DevelopmentCardLargeViewComponent developmentCardLargeViewComponent;


    @Inject
    public DevelopmentCardComponent() {
    }

    @OnRender
    public void setupRender() {
        // this.cardImage.setImage(new Image("path/to/card/image.png"));
    }


    @FXML
    public void cardOnClicked() {
        // This method can be overridden in subclasses to handle card click events
        developmentCardLargeViewComponent.cardsScreenPane = this.cardsScreenPane;
        developmentCardLargeViewComponent.inGamePane = this.inGamePane;

        this.cardsScreenPane.setEffect(new BoxBlur(10, 10, 3));
        this.cardsScreenPane.setDisable(true);
        this.inGamePane.getChildren().add(developmentCardLargeViewComponent);
    }
}
