package de.uniks.stp25.controller;


import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

@Controller(view = "InGameScreen.fxml")
@Title("Out West - InGame")
public class InGameScreenController {
    @FXML
    public StackPane root;
    @FXML
    public ImageView backgroundView;
    @FXML
    public HBox musicContainer;
    @FXML
    public Text messageText;
    @FXML
    public Button leaveButton;
    @FXML
    public StackPane leftPopupContainer;
    @FXML
    public Button playerButton;
    @FXML
    public VBox mapComponentContainer;
    @FXML
    public HBox ownRessourceComponentContainer;
    @FXML
    public StackPane rightPopupContainer;
    @FXML
    public Button twoDButton;
    @FXML
    public Button threeDButton;
    @FXML
    public HBox diceComponentContainer;
    @FXML
    public Button buildButton;
    @FXML
    public Button skipButton;
    @FXML
    public Button chatButton;
    @FXML
    public ImageView logoView;

    @SubComponent
    @Inject
    MusicSettingComponent musicSettingComponent;
    @Inject
    App app;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameImageRepository inGameImageRepository;

    @Param("gameId")
    public String currentGameId;

    private String style = InGameImageRepository.TWO_D_STYLE;

    @Inject
    public InGameScreenController() {
    }


    @OnRender
    public void setupRender() {
        // add backgrund Image
        backgroundView.fitHeightProperty().bind(root.heightProperty());
        backgroundView.fitWidthProperty().bind(root.widthProperty());
        backgroundView.setImage(null);


        // add music player
        musicContainer.getChildren().add(musicSettingComponent);

        // add group logo
        logoView.setImage(Constants.LOGO_ICON);
    }

    @OnDestroy
    public void cleanup() {
        subscriber.dispose();
    }
}
