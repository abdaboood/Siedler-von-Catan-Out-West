package de.uniks.stp25.component;

import de.uniks.stp25.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;

import javax.inject.Inject;

@Component(view = "GameRoom.fxml")
public class GameRoomComponent extends StackPane {

    @FXML
    ScrollPane gamersScroll;
    @FXML
    ListView<User> gamersList;
    @FXML
    Label playersNrOnStart;
    @FXML
    StackPane rootPane;
    @FXML
    VBox lobbyBox;

    public StackPane container;

    @SubComponent
    @Inject
    LobbySettingsComponent lobbySettingsCom;
    @SubComponent
    @Inject
    LeaveLobbyNotifComponent
            leaveLobbyNotifCom;


    @Inject
    public GameRoomComponent() {}

    public void headToSettings() {
        lobbySettingsCom.rootPane = this.rootPane;
        lobbySettingsCom.lobbyBox = this.lobbyBox;
        lobbyBox.setDisable(true);
        lobbyBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(lobbySettingsCom);
    }

    public void leaveLobby() {
        leaveLobbyNotifCom.rootPane = this.rootPane;
        leaveLobbyNotifCom.lobbyBox = this.lobbyBox;
        // pass the container to the leaveLobbyNotifCom
        leaveLobbyNotifCom.container = this.container;

        lobbyBox.setDisable(true);
        lobbyBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(leaveLobbyNotifCom);
    }

    public void notReadyButton() {
    }

    public void startGame() {
    }


}
