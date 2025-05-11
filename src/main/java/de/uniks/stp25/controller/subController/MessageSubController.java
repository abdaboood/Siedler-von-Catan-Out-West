package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.Controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

public class MessageSubController implements Controller {
    private Parent parent;
    @Override
    public void init() {
        final FXMLLoader loader = new FXMLLoader(Main.class.getResource("subView/MessageSub.fxml"));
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
