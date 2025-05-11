package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.Controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class GameListJoinGameController implements Controller {
    @FXML
    PasswordField lobbyPasswordField;
    @FXML
    Button joinButton;
    @FXML
    Button returnButton;
    private StackPane rootPane;
    private Parent parent;
    private VBox gameListContentBox;


    public GameListJoinGameController(StackPane rootPane) {
        this.rootPane = rootPane;
    }

    @Override
    public void init() {
        final FXMLLoader loader = new FXMLLoader(Main.class.getResource("subView/GameListJoinGame.fxml"));
        loader.setControllerFactory(c -> this);
        try {
            this.parent = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Parent render() {
        modifyGameListView();
        return this.parent;
    }

    @FXML
    private void returnToGameList(ActionEvent actionEvent) {
        gameListContentBox.setDisable(false);
        gameListContentBox.setEffect(null);
        this.rootPane.getChildren().remove(this.parent);
    }

    @FXML
    private void joinGame() {
        //TODO: implement join game logic
    }

    private void modifyGameListView() {
        gameListContentBox = (VBox) this.rootPane.lookup("#gameListContentBox");
        gameListContentBox.setDisable(true);
        gameListContentBox.setEffect(new BoxBlur());
        this.rootPane.getChildren().add(this.parent);
    }

    @Override
    public String getTitle() {
        return "Out West - MainScreen - Transition - Join Game";
    }

    @Override
    public void destroy() {

    }

    @Override
    public void setup() {

    }
}
