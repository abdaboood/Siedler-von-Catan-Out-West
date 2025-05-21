package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.util.Constants;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Controller
public class WelcomeScreenController{
    @FXML
    public Button pressAnyButton;
    @FXML
    public VBox container;
    @FXML
    private StackPane root;
    @FXML
    private ImageView background;

    private final App app;

    @Inject
    public WelcomeScreenController(App app ) {this.app = app;}

    @OnInit
    public void getTitle() {
         app.stage().setTitle("Out West - WelcomeScreen");
    }

    @OnRender
    public void render() {
        background.setImage(Constants.BACKGROUND_IMAGE);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());
        background.setPreserveRatio(false);

        pressAnyButton.setOnAction(actionEvent -> app.show("/authScreen"));
        pressAnyButton.setOnKeyPressed(keyEvent -> app.show("/authScreen"));
    }

    private void backgroundHandler() {
        container.setBackground(new Background(new BackgroundImage(
                Constants.BACKGROUND_IMAGE,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, false)
        )));
    }
}
