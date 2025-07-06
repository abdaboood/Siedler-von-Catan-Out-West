package de.uniks.stp25.component;

import de.uniks.stp25.api.MessagesApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import io.reactivex.rxjava3.subjects.PublishSubject;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import static de.uniks.stp25.service.sound.enums.SoundEffect.DELETE_MESSAGE;

@Component(view = "GroupChatMessages.fxml")
public class GroupChatMessageComponent extends HBox implements ReusableItemComponent<Message> {

    @FXML
    public Button deleteMsgButton;
    @FXML
    public Label senderLabel;
    @FXML
    public TextFlow messageTextFlow;
    @FXML
    public VBox messageContainer;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber;
    @Inject
    public UsersApi usersApi;
    @Inject
    public MessagesApi messagesApi;
    @Inject
    SoundService soundService;

    Message message;
    public PublishSubject<String> senderName = PublishSubject.create();
    GameDto gameDto;

    @Inject
    public GroupChatMessageComponent() {
    }


    @Override
    public void setItem(@NotNull Message item) {
        this.message = item;
        messageTextFlow.getChildren().clear();

        Text text = new Text(message.body());
        text.wrappingWidthProperty().bind(messageTextFlow.widthProperty());
        messageTextFlow.getChildren().add(text);

        subscriber.subscribe(usersApi.getUser(tokenStorage.getAccessToken(), message.sender()), sender -> Platform.runLater(() -> {
            assert sender.body() != null;
            senderName.onNext(sender.body().name());
        }), throwable -> System.err.println("GroupChatMessageComp/getUser : " + throwable.getMessage()));

        senderLabel.setTextFill(Color.DARKGOLDENROD);
        if (message.sender().equals(tokenStorage.getUserId())) {
            senderLabel.setText("ME");
            deleteMsgButton.setVisible(true);
            messageContainer.setAlignment(Pos.CENTER_RIGHT);
            messageTextFlow.setTextAlignment(TextAlignment.RIGHT);
        } else {
            senderLabel.setText("");
            deleteMsgButton.setVisible(false);
            messageContainer.setAlignment(Pos.CENTER_LEFT);
            messageTextFlow.setTextAlignment(TextAlignment.LEFT);
        }

        senderName.subscribe(result -> {
            if (!tokenStorage.getUserId().equals(message.sender())) {
                senderLabel.setText(result);
            }
        }, throwable -> System.err.println("GroupChatMessageComp/getUser : " + throwable.getMessage()));

    }

    public void deleteMessage() {
        subscriber.subscribe(messagesApi.deleteMessageGames(gameDto._id(), message._id()),
                response -> {
                    if (!response.isSuccessful()) {
                        System.err.println("Failed to delete message: " + response.message());
                    } else {
                        if (soundService != null) {
                            try {
                                soundService.play(DELETE_MESSAGE);
                            } catch (Exception e) {
                                System.err.println("Fehler beim Abspielen des Sounds: " + e);
                            }
                        }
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
        message = null;
        messageTextFlow.getChildren().clear();
        senderLabel.setText("");
        deleteMsgButton.setVisible(false);
        deleteMsgButton.setDisable(true);
    }

}
