package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.MainScreenSettingsComponent;

import de.uniks.stp25.model.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;


@Controller
@Title("Out West - MainScreen")
public class MainScreenController {
    //// FXML fields
    @FXML
    StackPane rootPane;
    @FXML
    VBox mainBox;
    @FXML
    ListView<User> onlineUsersList;
    @FXML
    StackPane container;
    @FXML
    ScrollPane userScroll;
    @FXML
    ScrollPane messageScroll;
    @FXML
    ListView<Message> messageList;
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
    public GameListComponent
            gameListComponent;
    @SubComponent
    @Inject
    public MainScreenSettingsComponent
            mainScreenSettingsCom;


    @Inject
    public MainScreenController() {
    }

    @OnRender
    public void render() {
        gameListComponent.container = this.container;
        this.container.getChildren().add(gameListComponent);
    }

    public void logout() {
        app.show("/authScreen");
    }

    public void headToSettings() {
        mainScreenSettingsCom.rootPane = this.rootPane;
        mainScreenSettingsCom.mainBox = this.mainBox;
        mainBox.setDisable(true);
        mainBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(mainScreenSettingsCom);
    }

    public void sendMessage() {
        if (messageField.getText() == null || messageField.getText().isEmpty()) {
            return;
        }
        //TODO: messageService needed
        System.out.println("Send message: " + messageField.getText());
        messageField.clear();
    }

}