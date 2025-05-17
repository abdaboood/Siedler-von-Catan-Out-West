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
