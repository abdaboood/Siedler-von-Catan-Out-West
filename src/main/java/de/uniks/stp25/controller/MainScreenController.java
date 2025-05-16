package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.controller.subController.OnlineUsersSubController;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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
    PioneersApiService pioneersApiService;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;
    @Inject
    EventListener eventListener;
    @Inject
    Subscriber subscriber;
    @SubComponent
    @Inject
    GameListComponent gameListComponent;
    private Parent parent;
    private User user;

    private final ObservableList<User> users = FXCollections.observableArrayList();
    @Inject
    public MainScreenController() {

    }



    @OnInit
    public void init() {
        System.out.println("onlineUsersList = " + onlineUsersList);
        // Setze die Items der ListView auf die ObservableList
        onlineUsersList.setItems(users);

        // Setze eine CellFactory, um User-Namen anzuzeigen
        onlineUsersList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        // Lade initial die User von API (auf JavaFX Thread!)
        pioneersApiService.findAll()
                .subscribeOn(Schedulers.io())
                .subscribe(
                        list -> Platform.runLater(() -> users.setAll(list)),
                        error -> System.err.println("Fehler beim Laden der Nutzer: " + error.getMessage())
                );

        // Abonniere Events, um die Liste dynamisch zu aktualisieren
        subscriber.subscribe(eventListener.listen("users.*.*", User.class), event -> {
            Platform.runLater(() -> {
                switch (event.suffix()) {
                    case "created" -> users.add(event.data());
                    case "updated" -> {
                        users.replaceAll(user -> user.getId().equals(event.data().getId()) ? event.data() : user);
                    }
                    case "deleted" -> users.removeIf(user -> user.getId().equals(event.data().getId()));
                }
            });
        });
        /*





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
         */

    }


   /* @OnRender
    public Parent render() throws IOException {
        return this.parent;

    }*/


    @OnRender
    public Parent render() {
        gameListComponent.stackPane = this.stackPane;
        stackPane.getChildren().add(gameListComponent);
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

}