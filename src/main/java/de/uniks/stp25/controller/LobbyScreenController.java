package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Controller(view = "LobbyScreen.fxml")
@Title("Out West - LobbyScreen")
public class LobbyScreenController {
    @FXML
    public ImageView background;
    @FXML
    public MediaView vid;
    @FXML
    public HBox musicContainer;
    @FXML
    public Label lobbynameLabel;
    @FXML
    public Button settingsButton;
    @FXML
    public Button leaveButton;
    @FXML
    public VBox userListContainer;
    @FXML
    public VBox userContainer;
    @FXML
    public Button chatButton;
    @FXML
    public Text readyMemberText;
    @FXML
    public Button startButton;
    @FXML
    public ImageView groupLogo;

    @Inject
    App app;

    @Inject
    public LobbyScreenController() {}

    @OnRender
    public void setupRender() {
        // TODO Implement basic functions for this controller
    }

    @OnRender
    public void addGameMemberComponent() {
        // TODO Implement and show the GroupMemberList in the userListContainer
    }

    @OnRender
    public void addUserComponent() {
        // TODO Implement and show the Component showing the own user and his options
    }

    @OnRender
    public void addMusicComponent() {
        // TODO add the MusicSettingsComponent
    }
}

