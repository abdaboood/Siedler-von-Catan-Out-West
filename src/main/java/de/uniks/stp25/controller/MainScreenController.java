package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UserNewDto;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.LogoutComponent;
import de.uniks.stp25.component.MainScreenSettingsComponent;
import de.uniks.stp25.component.OnlineUserComponent;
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
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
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
    ListView<UserNewDto> onlineUsersList;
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
    @Inject
    PioneersApiService pioneersApiService;

    //// SubComponents
    @SubComponent
    @Inject
    public GameListComponent gameListComponent;
    @SubComponent
    @Inject
    public MainScreenSettingsComponent
            mainScreenSettingsCom;
    @SubComponent
    @Inject
    public LogoutComponent logoutComponent;

    @SubComponent
    @Inject
    public OnlineUserComponent onlineUsersComponent;

    //// Model
    private UserNewDto user;


    @Inject
    public MainScreenController() {
    }

    @OnInit
    void init(){
    }

    @OnRender
    void render() {
        gameListComponent.container = this.container;
        this.container.getChildren().add(gameListComponent);

        // OnlineUsers
        userScroll.setContent(onlineUsersComponent);
    }

    public void logout() {
        logoutComponent.parentPane = this.rootPane;
        logoutComponent.mainRoot = this.mainBox;
        mainBox.setDisable(true);
        mainBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(logoutComponent);

        logoutComponent.setPrefSize(320, 240);
        logoutComponent.setMaxSize(320, 240);
        logoutComponent.setMinSize(320, 240);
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
        messageField.clear();
    }

    @OnDestroy
    void destroy(){
        subscriber.dispose();
    }

}