package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.controller.Controller;
import de.uniks.stp25.model.User;
import de.uniks.stp25.ws.EventListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.io.IOException;

public class OnlineUsersSubController implements Controller {
    private Parent parent;
    @FXML
    ListView<User> userListView;

    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    Subscriber subscriber;
    @Inject
    EventListener eventListener;

    private final ObservableList<User> users = FXCollections.observableArrayList();

    @Inject
    public void setPioneersApiService(PioneersApiService pioneersApiService) {
        this.pioneersApiService = pioneersApiService;
    }

    @Override
    public void init() {
        final FXMLLoader loader = new FXMLLoader(Main.class.getResource("subView/OnlineUsersSub.fxml"));
        loader.setControllerFactory(c -> this);
        try {
            this.parent = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Lade die Nutzer
        pioneersApiService.findAll().subscribe(users::setAll);

        // Binde Liste an ListView
        if (userListView != null) {
            userListView.setItems(users);
            userListView.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(User item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getName());
                    }
                }
            });
        }

        // Liste aktualisieren
        subscriber.subscribe(eventListener.listen("users.*.*", User.class),event->{
            switch (event.suffix()){
                case "created"->users.add(event.data());
                case "updated"->users.replaceAll(user->user.getId().equals(event.data().getId())?event.data():user);
                case "deleted"->users.removeIf(user->user.getId().equals(event.data().getId()));
            }
        });

    }

    @Override
    public Parent render() {
        return this.parent;
    }

    @Override
    public String getTitle() {
        return "";
    }

    @Override
    public void destroy() {
        subscriber.dispose();

    }

    @Override
    public void setup() {

    }

}
