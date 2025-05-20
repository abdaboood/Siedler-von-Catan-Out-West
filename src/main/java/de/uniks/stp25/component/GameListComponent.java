package de.uniks.stp25.component;

import de.uniks.stp25.api.LobbyApiService;
import de.uniks.stp25.api.dto.GameDto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;

import javax.inject.Inject;

@Component(view = "GameList.fxml")
public class GameListComponent extends StackPane {

    //// FXML fields
    @FXML
    VBox gameBox;
    @FXML
    ScrollPane gameScroll;
    @FXML
    StackPane rootPane;
    @FXML
    ListView<GameDto> gameList;
    public StackPane container;

    //// Injections
    @Inject
    LobbyApiService lobbyApiService;

    //// SubComponents
    @SubComponent
    @Inject
    GameListCreateGameComponent gameListCreateGameCom;

    ///// Observables
    private final ObservableList<GameDto> games = FXCollections.observableArrayList();


    @Inject
    public GameListComponent() {}

    public void createGame() {
        gameListCreateGameCom.rootPane = this.rootPane;
        gameListCreateGameCom.gameBox = this.gameBox;
        // pass the container to the gameListCreateGameCom
        gameListCreateGameCom.container = this.container;

        gameBox.setDisable(true);
        gameBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(gameListCreateGameCom);
    }

}
