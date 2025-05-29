package de.uniks.stp25.component;

import org.fulib.fx.annotation.controller.Component;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UserNewDto;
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
import java.util.List;
import java.util.stream.Collectors;

@Component(view="OnlineUsers.fxml")
public class OnlineUserComponent extends StackPane {

    @FXML
    public ListView<UserNewDto> onlineUsersList;




    private final ObservableList<UserNewDto> users = FXCollections.observableArrayList();

    @Inject
    public PioneersApiService pioneersApiService;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;

    @Inject
    public OnlineUserComponent() {}


    @OnInit
    public void init() {
        // load user
        pioneersApiService.getUsers(tokenStorage.getAccessToken()).subscribe(response -> {
            if (response.isSuccessful()) {
                List<UserNewDto> userList = response.body().stream()
                        .filter(user -> "online".equalsIgnoreCase(user.status()))
                        .collect(Collectors.toList());
                Platform.runLater(() -> users.setAll(userList));
            } else {
                System.out.println("Fehler beim Laden der User: " + response.code());
            }
        }, Throwable::printStackTrace);


        // connect webSocket
        subscriber.subscribe(eventListener.listen("users.*.*", UserNewDto.class), event -> {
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



        /*
        subscriber.subscribe(
                eventListener.listen("users.*.*", UserNewDto.class),
                event -> {
                    System.out.println("🔔 Event empfangen: " + event.suffix() + " | " + event.data());

                    Platform.runLater(() -> {
                        switch (event.suffix()) {
                            case "created" -> {
                                System.out.println("➕ Benutzer erstellt: " + event.data().name());
                                users.add(event.data());
                            }
                            case "updated" -> {
                                System.out.println("🔄 Benutzer aktualisiert: " + event.data().name() + ", Status: " + event.data().status());
                                users.removeIf(u -> u._id().equals(event.data()._id()));
                                if (!event.data().status().equalsIgnoreCase("offline")) {
                                    users.add(event.data());
                                }
                            }
                            case "deleted" -> {
                                System.out.println("❌ Benutzer gelöscht: " + event.data().name());
                                users.removeIf(u -> u._id().equals(event.data()._id()));
                            }
                        }

                        // Optional: aktuelle Liste anzeigen
                        System.out.println("📃 Aktuelle Benutzerliste:");
                        users.forEach(u -> System.out.println(" - " + u.name() + " (" + u.status() + ")"));
                    });
                }
        );*/
    }

    @OnRender
    public Parent render() {
        onlineUsersList.setItems(users);
        onlineUsersList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(UserNewDto user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.name());
            }
        });
        return this;
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}

