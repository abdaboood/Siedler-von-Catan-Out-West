package de.uniks.stp25.component;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.Controller;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;
import java.io.IOException;

@Component(view = "Message.fxml")
public class MessageComponent extends VBox {
    @FXML
    HBox messageBubble;
    @FXML
    Label usernameLabel;
    @FXML
    Text textBody;
    @FXML
    Text timeLabel;

    @Inject
    public MessageComponent(){}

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

}
