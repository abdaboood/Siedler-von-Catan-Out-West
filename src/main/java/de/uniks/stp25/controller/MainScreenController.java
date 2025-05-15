package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import org.fulib.fx.annotation.controller.Controller;


@Controller
public class MainScreenController{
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
    @FXML
    VBox switchableBox;

    //@Inject
    //PioneersApiService pioneersApiService;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;
    @Inject
    EventListener eventListener;
    @Inject
    Subscriber subscriber;




    private Parent parent;
    private User user;

    @Inject
    public MainScreenController() {

    }



    //@OnInit
    /*public void init() {
        final FXMLLoader loader = new FXMLLoader(Main.class.getResource("view/MainScreen.fxml"));
        loader.setControllerFactory(c -> this);
        try {
            this.parent = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // view for gameListController
        GameListController gameListController = new GameListController();
        gameListController.init();
        switchableBox.getChildren().add(gameListController.render());


        /*OnlineUsersSubController onlineUsersSubController = new OnlineUsersSubController();
        onlineUsersSubController.setPioneersApiService(this.pioneersApiService);

        onlineUsersSubController.init();
        userBox.getChildren().add(onlineUsersSubController.render());

    }*/


   /* @OnRender
    public Parent render() throws IOException {
        return this.parent;

    }*/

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

}