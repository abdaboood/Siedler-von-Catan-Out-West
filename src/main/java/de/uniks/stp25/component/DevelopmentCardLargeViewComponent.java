package de.uniks.stp25.component;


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


    @Inject
    public DevelopmentCardLargeViewComponent() {
    }

    @OnRender
    public void setupRender() {
        //this.cardImage.setImage();
    }

    @FXML
    public void exitButtonOnClicked() {
        this.cardsScreenPane.setEffect(null);
        this.cardsScreenPane.setDisable(false);
        this.inGamePane.getChildren().remove(this);
    }

    @FXML
    public void useCardButtonOnClicked() {
        // This method can be overridden in subclasses to handle use card button click events
    }

}
