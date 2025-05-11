package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.Controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class GameListCreateGameController implements Controller {
    @FXML
    TextField gameNameField;
    @FXML
    ChoiceBox<Integer> playerCount;
    @FXML
    Button createGameButton;
    @FXML
    Button returnButton;
    @FXML
    TextField passwordField;
    @FXML
    CheckBox passwordCheckBox;
    private Parent parent;
    private StackPane rootPane;
    private VBox gameListContentBox;
    private Integer selectedItem;

    public GameListCreateGameController(StackPane rootPane) {
        this.rootPane = rootPane;
    }

    @Override
    public void init() {
        final FXMLLoader loader = new FXMLLoader(Main.class.getResource("subView/GameListCreateGame.fxml"));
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
        playerCount.getItems().addAll(1, 2, 3, 4);
        playerCount.setOnAction(this::getPlayerCount);
        return this.parent;
    }

    @FXML
    private void handlePasswordCheck() {
        boolean selected = passwordCheckBox.isSelected();
        passwordField.setVisible(selected);
    }

    @FXML
    private void returnToGameList(ActionEvent actionEvent) {
        gameListContentBox.setDisable(false);
        gameListContentBox.setEffect(null);
        this.rootPane.getChildren().remove(this.parent);
    }

    @FXML
    private void createGame() {
        //TODO: implement create game logic
    }

    private void modifyGameListView() {
        gameListContentBox = (VBox) this.rootPane.lookup("#gameListContentBox");
        gameListContentBox.setDisable(true);
        gameListContentBox.setEffect(new BoxBlur());
        this.rootPane.getChildren().add(this.parent);
    }

    private void getPlayerCount(ActionEvent actionEvent) {
        selectedItem = playerCount.getValue();
        if (selectedItem > 1) {
            passwordCheckBox.setDisable(false);
        } else {
            passwordCheckBox.setDisable(true);
            passwordCheckBox.setSelected(false);
            passwordField.setVisible(false);
        }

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
