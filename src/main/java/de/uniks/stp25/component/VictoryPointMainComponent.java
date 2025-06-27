package de.uniks.stp25.component;

import de.uniks.stp25.api.dto.GameDto;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

@Component(view = "VictoryPointMain.fxml")
public class VictoryPointMainComponent extends StackPane {
    @FXML
    public StackPane victoryPointMainComponentRoot;
    @FXML
    public Button victoryPointsCloseButton;
    @FXML
    public HBox victoryPointContainer;

    @Param("gameId")
    String gameId;

    private final int maxVictoryPoints = 0;

    @OnRender
    public void render() {

    }
}
