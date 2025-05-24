package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UserNewDto;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.LogoutComponent;
import de.uniks.stp25.component.MainScreenSettingsComponent;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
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
import java.util.List;
import java.util.stream.Collectors;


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

    //// Model
    private UserNewDto user;

    private final ObservableList<UserNewDto> users = FXCollections.observableArrayList();


    @Inject
    public MainScreenController() {
    }

    @OnRender
    void render() {
        gameListComponent.container = this.container;
        this.container.getChildren().add(gameListComponent);
        
        pioneersApiService.getUsers(tokenStorage.getAccessToken()).subscribe(response -> {
            if (response.isSuccessful()) {
                // Debug-Ausgabe: Alle User mit Status ausgeben
                //response.body().forEach(user ->
                //        System.out.println("User: " + user.name() + " | Status: " + user.status())
                //);
                List<UserNewDto> userList = response.body().stream()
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
            protected void updateItem(UserNewDto user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.name());
            }
        });

        subscriber.subscribe(eventListener.listen("users.*.*", UserNewDto.class), event -> {
            switch (event.suffix()) {
                case "created" -> users.add(event.data());
                case "updated" -> {
                    System.out.println("Update user: " + event.data().name() + " | Status: " + event.data().status() + " | ID: " + event.data()._id());
                    // If the user does not exist, add it
                    if (users.stream().noneMatch(user -> user._id().equals(event.data()._id()))) {
                        users.add(event.data());
                    }
                    users.replaceAll(user -> user._id().equals(event.data()._id()) ? event.data() : user);
                    // Filter out offline users
                    users.removeIf(user -> user.status().equals("offline"));


                }
                case "deleted" -> users.removeIf(user -> user._id().equals(event.data()._id()));
            }
        });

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

}