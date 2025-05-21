package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UpdateUserDto;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;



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
    @Inject
    PioneersApiService pioneersApiService;

    //// SubComponents
    @SubComponent
    @Inject
    GameListComponent gameListComponent;

    //// Model
    private User user;

    private final ObservableList<User> users = FXCollections.observableArrayList();


    @Inject
    public MainScreenController() {
    }


    @OnRender
    void render() {
        gameListComponent.stackPane = this.stackPane;
        stackPane.getChildren().add(gameListComponent);

        pioneersApiService.getUsers(tokenStorage.getAccessToken()).subscribe(response -> {
            if (response.isSuccessful()) {
                // Debug-Ausgabe: Alle User mit Status ausgeben
                //response.body().forEach(user ->
                //        System.out.println("User: " + user.name() + " | Status: " + user.status())
                //);
                List<User> userList = response.body().stream()
                        .filter(user -> "online".equalsIgnoreCase(user.status()))
                        .collect(Collectors.toList());

                Platform.runLater(() -> users.setAll(userList));
            } else {
                System.out.println("Fehler beim Laden der User: " + response.code());
            }
        }, throwable -> {
            throwable.printStackTrace();
        });

        onlineUsersList.setItems(users);
        onlineUsersList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.name());
            }
        });



        subscriber.subscribe(eventListener.listen("users.*.*", User.class), event -> {
            switch (event.suffix()) {
                case "created" -> users.add(event.data());
                case "updated" -> {
                    System.out.println("Update user: " + event.data().name() + " | Status: " + event.data().status() + " | ID: " + event.data()._id());
                    users.replaceAll(user -> user._id().equals(event.data()._id()) ? event.data() : user);
                    users.removeIf(user -> user.status().equals("offline"));
                }
                case "deleted" -> users.removeIf(user -> user._id().equals(event.data()._id()));
            }
        });


    }




    public void logout() {
//        if (this.user == null) {
//            return;
//        }
        app.show("/authScreen");
        //System.out.println("Logout user: " + this.user.getName());
    }

    public void sendMessage() {
        if (messageField.getText() == null || messageField.getText().isEmpty()) {
            return;
        }
        //TODO: messageService needed
        System.out.println("Send message: " + messageField.getText());
        messageField.clear();
    }

    public String getTitle() {
        return "Out West - MainScreen";
    }


    public void setup() {
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }

}