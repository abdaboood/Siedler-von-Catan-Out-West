package de.uniks.stp25.component;

import de.uniks.stp25.App;
import java.util.function.Consumer;
import org.fulib.fx.annotation.controller.Component;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javafx.scene.input.MouseEvent;
import java.util.List;

import java.util.stream.Collectors;

@Component(view="OnlineUsers.fxml")
public class OnlineUserComponent extends StackPane {
    @Inject
    public PioneersApiService pioneersApiService;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;
    @Inject
    App app;

    @FXML
    public ListView<User> onlineUsersList;
    private Consumer<User> onUserDoubleClicked;

    private final ObservableList<User> users = FXCollections.observableArrayList();

    @FXML
    private void onMouseClicked(MouseEvent event) {
        if (event.getClickCount() == 2) {
            User selected = onlineUsersList.getSelectionModel().getSelectedItem();
            if (selected != null && onUserDoubleClicked != null) {
                onUserDoubleClicked.accept(selected);
            }
        }
    }


    @Inject
    public OnlineUserComponent() {}


    @OnInit
    public void init() {
        // load user
        pioneersApiService.getUsers(tokenStorage.getAccessToken()).subscribe(response -> {
            if (response.isSuccessful()) {
                List<User> userList = response.body().stream()
                        .filter(user -> "online".equalsIgnoreCase(user.status()))
                        .collect(Collectors.toList());
                Platform.runLater(() -> users.setAll(userList));
            } else {
                System.out.println("Fehler beim Laden der User: " + response.code());
            }
        }, Throwable::printStackTrace);


        // connect webSocket
        subscriber.subscribe(eventListener.listen("users.*.*", User.class), event -> {
            Platform.runLater(() -> {
                System.out.println("Event empfangen: " + event.suffix() + " für User: " + event.data()._id());
                switch (event.suffix()) {
                    case "created" -> users.add(event.data());

                    case "updated" -> {
                        if (users.stream().noneMatch(u -> u._id().equals(event.data()._id()))) {
                            users.add(event.data());
                        }
                        users.replaceAll(u -> u._id().equals(event.data()._id()) ? event.data() : u);
                        users.removeIf(u -> u.status().equalsIgnoreCase("offline"));
                    }

                    case "deleted" -> users.removeIf(u -> u._id().equals(event.data()._id()));
                }
            });
        });

    }

    @OnRender
    public Parent render() {
        onlineUsersList.setItems(users);
        onlineUsersList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.name());
            }
        });
        return this;
    }

    public void setOnUserDoubleClicked(Consumer<User> callback) {
        this.onUserDoubleClicked = callback;
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}

