package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

@Component(view = "VictoryPointSub.fxml")
public class VictoryPointSubComponent extends VBox {
    @FXML
    public VBox victoryPointSubComponent;
    @FXML
    public StackPane victoryPointPlayerContainer;
    @FXML
    public ImageView victoryPointImageView;
    @FXML
    public Label victoryPointNumberLabel;


}
