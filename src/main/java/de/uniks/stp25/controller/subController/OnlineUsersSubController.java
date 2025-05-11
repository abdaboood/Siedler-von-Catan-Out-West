package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.Controller;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;

import java.io.IOException;

public class OnlineUsersSubController implements Controller {
    @FXML
    Label onlineUserLabel;
    private Parent parent;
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

    }

    @Override
    public void setup() {

    }

}
