package de.uniks.stp25.component;

import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.service.TokenStorage;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Component(view = "Message.fxml")
public class MessageComponent extends VBox implements ReusableItemComponent<Message> {
    @FXML
    HBox messageBubble;
    @FXML
    Label usernameLabel;
    @FXML
    TextFlow textBody;
    @FXML
    Text timeLabel;
    @Inject
    TokenStorage tokenStorage;
    public String otherUserName;

    @Inject
    public MessageComponent() {
    }

    @Override
    public void setItem(@NotNull Message item) {
        textBody.getChildren().clear();

        Text text = new Text(item.body());
        text.wrappingWidthProperty().bind(textBody.widthProperty());
        text.setFont(Font.font(15));
        textBody.getChildren().add(text);

        if (Objects.equals(item.sender(), tokenStorage.getUserId())) {
            usernameLabel.setText("Me: ");
            String time = formatTime(item.createdAt());
            timeLabel.setText(time);
            messageBubble.setStyle("-fx-background-color: #a95011; -fx-background-radius: 10;");
        } else {
            usernameLabel.setText(otherUserName + ": ");
            String time = formatTime(item.createdAt());
            timeLabel.setText(time);
            messageBubble.setStyle("-fx-background-color: #d38d27; -fx-background-radius: 10;");
        }
    }

    private String formatTime(String serverTime) {
        ZonedDateTime time = ZonedDateTime.parse(serverTime).withZoneSameInstant(ZoneId.of("Europe/Berlin"));
        return time.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy HH:mm:ss"));
    }
}
