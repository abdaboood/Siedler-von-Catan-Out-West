package de.uniks.stp25.controller.subController;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.Controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

import java.io.IOException;

public class MessageSubController implements Controller {
    @FXML
    HBox messageBubble;
    @FXML
    Label usernameLabel;
    @FXML
    Text textBody;
    @FXML
    Text timeLabel;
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

    public void setMessage(String text, boolean ownMessage) {
        textBody.setText(text);
        if (ownMessage) {
            usernameLabel.setText("Me");
            messageBubble.setAlignment(Pos.TOP_RIGHT);
        } else {
            //TODO: get the username of the other user
            usernameLabel.setText("Other User");
            messageBubble.setAlignment(Pos.TOP_LEFT);
        }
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
