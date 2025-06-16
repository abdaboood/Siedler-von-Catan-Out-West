package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Component(view = "OnlineUsers.fxml")
public class OnlineUserComponent extends StackPane {
    public final ObservableList<User> users = FXCollections.observableArrayList();
    public final ObservableList<User> searchedUsers = FXCollections.observableArrayList();
    @Inject
    public UsersApi usersApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;
    @FXML
    public ListView<User> usersList;
    @FXML
    public TextField searchTextField;
    @FXML
    public Label noResultsFoundLabel;
    public StackPane root;
    @Inject
    App app;
    private Consumer<User> onUserDoubleClicked;

    @Inject
    public OnlineUserComponent() {
    }

    @FXML
    private void onMouseClicked(MouseEvent event) {
        if (event.getClickCount() == 1) {
            User selected = usersList.getSelectionModel().getSelectedItem();
            if (selected != null && onUserDoubleClicked != null) {
                onUserDoubleClicked.accept(selected);
            }
        }
    }

    @OnInit
    public void init() {
        // load user
        String accessToken = tokenStorage.getAccessToken();
        usersApi.getUsers(accessToken).subscribe(response -> {
            if (response.isSuccessful()) {
                assert response.body() != null;
                List<User> userList = response.body().stream()
                        .filter(user -> !user._id().equals(tokenStorage.getUserId())) // todo karim: man selbst wird nicht mehr angezeigt
                        .filter(user -> "online".equalsIgnoreCase(user.status()))
                        .sorted(Comparator.comparing(User::name, String.CASE_INSENSITIVE_ORDER))
                        .collect(Collectors.toList());
                Platform.runLater(() -> users.setAll(userList));
            }
        }, Throwable::printStackTrace);


        // connect webSocket
        subscriber.subscribe(eventListener.listen("users.*.*", User.class), event -> Platform.runLater(() -> {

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
            FXCollections.sort(users, Comparator.comparing(User::name, String.CASE_INSENSITIVE_ORDER));
        }));

    }

    //--------------------------------Search Online Users------------------------------//
    private void search(String keyword) {
        searchedUsers.clear();
        searchedUsers.setAll(users.stream().filter(user -> user.name().toLowerCase().replaceAll(" ", "")
                        .contains(keyword.toLowerCase().replaceAll(" ", "")))
                .sorted(Comparator.comparing(u -> u.name().startsWith(keyword) ? 0 : 1))
                .collect(Collectors.toList()));

        if (searchedUsers.isEmpty()) {
            noResultsFoundLabel.setVisible(true);
        }

        usersList.setItems(searchedUsers);
    }

    //--------------------------------Search Listener------------------------------//
    private final ChangeListener<String> searchFieldListener = new ChangeListener<>() {
        @Override
        public void changed(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
            noResultsFoundLabel.setVisible(false);
            if (newValue.isBlank()) {
                usersList.setItems(users);
            } else {
                search(newValue);
            }
        }
    };

    @OnRender
    public Parent render() {
        if (Objects.nonNull(searchTextField)) {
            searchTextField.textProperty().addListener(searchFieldListener);
        }

        usersList.setItems(users);

        usersList.setCellFactory(param -> new ListCell<>() {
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
        if (Objects.nonNull(searchTextField)) {
            searchTextField.textProperty().removeListener(searchFieldListener);
        }
    }
}

