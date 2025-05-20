package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.TokenStorage;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import org.fulib.fx.annotation.controller.Controller;


@Controller
public class MainScreenController{
    @FXML
    ListView<User> onlineUsersList;
    @FXML
    StackPane stackPane;
    @FXML
    ScrollPane userScroll;
    @FXML
    VBox userBox;
    @FXML
    ScrollPane messageScroll;
    @FXML
    VBox messageBox;
    @FXML
    TextField messageField;
    @FXML
    Button sendMessageButton;
    @FXML
    Button logoutButton;

    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;

    @Inject
    Subscriber subscriber;
    @SubComponent
    @Inject
    GameListComponent gameListComponent;

    private Parent parent;
    private User user;

    @Inject
    public MainScreenController() {

    }

    @OnRender
    public Parent render() {
        gameListComponent.stackPane = this.stackPane;
        stackPane.getChildren().add(gameListComponent);
        System.out.println();
        return this.parent;
    }



    //@FXML
    public void logout(ActionEvent actionEvent) {
        if(this.user == null) {
            return;
        }
        //TODO: authService needed
        System.out.println("Logout user: " + this.user.getName());
    }

    //@FXML
    public void sendMessage(ActionEvent actionEvent) {
        if (messageField.getText() == null || messageField.getText().isEmpty()) {
            return;
        }
        //TODO: messageService needed
        System.out.println("Send message: " + messageField.getText());
        messageField.clear();
    }

    //@Override
    public String getTitle() {
        return "Out West - MainScreen";
    }

    //@Override
    public void setup() {

    }

    //@Override
    public void destroy() {

    }

    // for testing
    public GameListComponent getGameListComponent() {
        return gameListComponent;
    }

}