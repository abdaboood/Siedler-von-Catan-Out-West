package de.uniks.stp25.component;

import de.uniks.stp25.api.MessagesApi;
import de.uniks.stp25.api.dto.Group;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import jakarta.websocket.OnClose;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.DELETE_MESSAGE;

@Component(view = "Message.fxml")
public class MessageComponent extends VBox implements ReusableItemComponent<Message> {
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public MessagesApi messagesApi;
    @Inject
    public Subscriber subscriber;
    @Inject
    SoundService soundService;

    public String otherUserName;
    @FXML
    Button deleteMsgButton;
    @FXML
    HBox messageBubble;
    @FXML
    Label usernameLabel;
    @FXML
    TextFlow textBody;
    @FXML
    Text timeLabel;
    Message item;
    Group group;


    @Inject
    public MessageComponent() {
    }

    @Override
    public void setItem(@NotNull Message item) {
        this.item = item;
        textBody.getChildren().clear();

        Text text = new Text(item.body());
        text.wrappingWidthProperty().bind(textBody.widthProperty());
        text.setFont(Font.font(15));
        textBody.getChildren().add(text);
        String time = formatTime(item.createdAt());

        if (Objects.equals(item.sender(), tokenStorage.getUserId())) {
            usernameLabel.setText("Me: ");
            timeLabel.setText(time);
            messageBubble.setStyle("-fx-background-color: #a95011; -fx-background-radius: 10;");
            deleteMsgButton.setVisible(true);
            deleteMsgButton.setDisable(false);
        } else {
            usernameLabel.setText(otherUserName + ": ");
            messageBubble.setStyle("-fx-background-color: #d38d27; -fx-background-radius: 10;");
            deleteMsgButton.setVisible(false);
            deleteMsgButton.setDisable(true);
        }
        timeLabel.setText(time);
    }

    private String formatTime(String serverTime) {
        ZonedDateTime time = ZonedDateTime.parse(serverTime).withZoneSameInstant(ZoneId.of("Europe/Berlin"));
        return time.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy HH:mm:ss"));
    }

    public void deleteMessage() {
        subscriber.subscribe(messagesApi.deleteMessage(group._id(), item._id()),
                response -> {
                    if (response.isSuccessful()) {
                        if (soundService != null) {
                            try {
                                soundService.play(DELETE_MESSAGE);
                            } catch (Exception e) {
                                System.err.println("Fehler beim Abspielen des Sounds: " + e);
                            }
                        }
                    } else {
                        System.err.println("Failed to delete message: " + response.message());
                    }
                },
                throwable -> System.err.println("Error deleting message: " + throwable.getMessage()));
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }

    @OnClose
    public void onClose() {
        item = null;
        otherUserName = null;
        textBody.getChildren().clear();
        usernameLabel.setText("");
        timeLabel.setText("");
        deleteMsgButton.setVisible(false);
        messageBubble.setStyle(null);
    }

}
