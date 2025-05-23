package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.ResourceService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;


@Controller
public class MainScreenController {

    //// FXML fields
    @FXML
    ListView<User> onlineUsersList;
    @FXML
    StackPane stackPane;
    @FXML
    ScrollPane userScroll;
    @FXML
    ScrollPane messageScroll;
    @FXML
    VBox messageBox;
    @FXML
    TextField messageField;

    //// Injections
    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;
    @Inject
    EventListener eventListener;
    @Inject
    Subscriber subscriber;

    //// SubComponents
    @SubComponent
    @Inject
    GameListComponent gameListComponent;

    //// Model
    private User user;


    @Inject
    public MainScreenController() {
    }

    @OnRender
    void render() {
        gameListComponent.stackPane = this.stackPane;
        stackPane.getChildren().add(gameListComponent);
    }

    public void logout() {
        tokenStorage.removeRefreshToken();
        app.show("/authScreen");
    }

    public void sendMessage() {
        if (messageField.getText() == null || messageField.getText().isEmpty()) {
            return;
        }
        //TODO: messageService needed
        messageField.clear();
    }

    @OnInit
    public void setTitle() {
         app.stage().setTitle("Out West - MainScreen");
    }


    public void setup() {
    }

    public void destroy() {
    }

}