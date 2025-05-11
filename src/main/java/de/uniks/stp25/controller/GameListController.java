package de.uniks.stp25.controller;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.subController.GameListCreateGameController;
import de.uniks.stp25.controller.subController.GameListJoinGameController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class GameListController implements Controller {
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
    private Parent parent;


    @Override
    public void init() {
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
        this.joinGameButton.setOnAction(this::joinGame);
        this.newGameButton.setOnAction(this::newGame);


        return this.parent;
    }

    private void newGame(ActionEvent actionEvent) {
        GameListCreateGameController gameListCreateGameCon = new GameListCreateGameController(this.rootPane);
        gameListCreateGameCon.init();
        gameListCreateGameCon.render();
    }

    private void joinGame(ActionEvent actionEvent) {
        GameListJoinGameController gameListJoinGameCon = new GameListJoinGameController(this.rootPane);
        gameListJoinGameCon.init();
        gameListJoinGameCon.render();
    }

    @Override
    public String getTitle() {
        return "Out West - MainScreen";
    }

    @Override
    public void destroy() {

    }

    @Override
    public void setup() {

    }

}
