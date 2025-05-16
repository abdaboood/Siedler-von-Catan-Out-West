package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.controller.Controller;
import de.uniks.stp25.model.User;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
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

    private final PioneersApiService pioneersApiService;
    private final Subscriber subscriber;
    private final EventListener eventListener;

    private final ObservableList<User> users = FXCollections.observableArrayList();

    public OnlineUsersSubController(PioneersApiService pioneersApiService,
                                    Subscriber subscriber,
                                    EventListener eventListener) {
        this.pioneersApiService = pioneersApiService;
        this.subscriber = subscriber;
        this.eventListener = eventListener;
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


        //pioneersApiService.findAll().subscribe(users::setAll);
        // Lade die Nutzer (auf JavaFX-Thread setzen!)
        pioneersApiService.findAll()
                .subscribeOn(Schedulers.io())
                .subscribe(
                        list -> Platform.runLater(() -> users.setAll(list)),
                        error -> {
                            // Fehler behandeln, z.B. Loggen oder UI-Info anzeigen
                            System.err.println("Fehler beim Laden der Nutzer: " + error.getMessage());
                        }
                );
        if (userListView != null) {
            userListView.setItems(users);
            userListView.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(User item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getName());
                }
            });
        }

        // Binde Liste an ListView
        /*if (userListView != null) {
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
        }*/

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
