package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;

@Component(view = "VictoryPointMain.fxml")
public class VictoryPointMainComponent extends StackPane {
    @FXML
    public StackPane victoryPointMainComponentRoot;
    @FXML
    public Button victoryPointsCloseButton;
    @FXML
    public HBox victoryPointContainer;
}
