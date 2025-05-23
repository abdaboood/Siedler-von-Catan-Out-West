package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;

import javax.inject.Inject;

@Component(view = "GameListEntry.fxml")
public class GameListEntryComponent extends HBox {
    @FXML
    Label lobbyNameLabel;
    @FXML
    Label hostLabel;
    @FXML
    Label playersCountLabel;
    public StackPane rootPane;
    public VBox gameBox;
    public StackPane container;

    @SubComponent
    @Inject
    JoinGameComponent
            joinGameCom;



    @Inject
    public GameListEntryComponent() {}
     public void joinGame() {
        //// TODO: pass rootPane, gameBox and container from GameListComponent to this
         /// schaue dir an, wie die Liste der Spieleinträge in der GameListComponent gerendert wurde. Jeder Eintrag
         /// ist ein GameListEntryComponent.
        joinGameCom.rootPane = this.rootPane;
        joinGameCom.gameBox = this.gameBox;
        // pass the container to the gameListJoinGameCom
        joinGameCom.container = this.container;

        gameBox.setDisable(true);
        gameBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(joinGameCom);
    }
}
