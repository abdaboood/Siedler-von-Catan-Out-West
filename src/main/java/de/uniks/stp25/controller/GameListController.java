package de.uniks.stp25.controller;

import de.uniks.stp25.Main;
import de.uniks.stp25.api.LobbyApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.controller.subController.GameListCreateGameController;
import de.uniks.stp25.controller.subController.GameListJoinGameController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import javax.inject.Inject;
import java.io.IOException;

public class GameListController implements Controller {

    @FXML
    VBox gameListContentBox;
    @FXML
    Button joinGameButton;
    @FXML
    Button newGameButton;
    @FXML
    VBox gameBox;
    @FXML
    ScrollPane gameScroll;
    @FXML
    StackPane rootPane;
    @FXML
    ListView<GameDto> gameList;

    @Inject
    LobbyApiService lobbyApiService;

    private final ObservableList<GameDto> games = FXCollections.observableArrayList();

    @Inject
    public GameListController() {
    }

    private Parent parent;

    @Override
    public void init() {
        lobbyApiService.findAll().subscribe(this.games::setAll);

        final FXMLLoader loader = new FXMLLoader(Main.class.getResource("view/GameList.fxml"));
        loader.setControllerFactory(c -> this);
        try {
            this.parent = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Parent render() {
        gameList.setItems(games);
        return this.parent;
    }

    @FXML
    private void newGame(ActionEvent actionEvent) {
        GameListCreateGameController gameListCreateGameCon = new GameListCreateGameController(this.rootPane);
        gameListCreateGameCon.init();
        gameListCreateGameCon.render();
    }

    @FXML
    private void joinGame(ActionEvent actionEvent) {
        GameListJoinGameController gameListJoinGameCon = new GameListJoinGameController(this.rootPane);
        gameListJoinGameCon.init();
        gameListJoinGameCon.render();
    }

    @Override
    public String getTitle() {
        return "";
    }

    @Override
    public void destroy() {
    }

    @Override
    public void setup() {
    }

}
