package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.api.MessagesApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.ws.EventListener;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.*;

@Component(view = "GruopChat.fxml")
public class GroupChatComponent extends StackPane implements ReusableItemComponent<GameDto> {

    @FXML
    public StackPane rootPane;
    @FXML
    public ImageView shootImageView;
    @FXML
    public TextField messageField;
    @FXML
    public ListView chatList;
    @FXML
    public Button exitButton;
    @Inject
    public MessagesApi messagesApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;

    public Button chatButton;
    public HBox box;

    @Inject
    public Provider<GroupChatMessageComponent> groupChatMessageComponentProvider;
    public ImageView exitImageView;
    public Button sendButton;
    @Inject
    public SoundService soundService;
    @Inject
    App app;

    public final ObservableList<Message> messages = FXCollections.observableArrayList();
    public final ObservableList<String> members = FXCollections.observableArrayList();

    public GameDto gameDto;


    @Inject
    public GroupChatComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        shootImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/weapon.png")).toExternalForm()));

        chatList.setItems(messages);
        chatList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            GroupChatMessageComponent groupChatMessageComponent = groupChatMessageComponentProvider.get();
            groupChatMessageComponent.gameDto = this.gameDto;
            return groupChatMessageComponent;
        }));
    }


    @Override
    public void setItem(@NotNull GameDto gameDto) {
        this.gameDto = gameDto;
        handleMessages();
    }

    public void handleMessages() {
        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".messages.*.*", Message.class), event -> {
            switch (event.suffix()) {
                case "created" -> {
                    if (messages.stream().noneMatch(m -> m._id().equals(event.data()._id()))) {
                        if (!event.data().sender().equals(tokenStorage.getUserId())) {
                            if (soundService != null) {
                                try {
                                    soundService.play(RECEIVE_MESSAGE);
                                } catch (Exception e) {
                                    System.err.println("Fehler beim Abspielen des Sounds: " + e);
                                }
                            }
                        }
                        messages.add(event.data());
                    }
                    Platform.runLater(() -> chatList.scrollTo(messages.size() - 1));
                }
                case "updated" -> messages.replaceAll(m -> m._id().equals(event.data()._id()) ? event.data() : m);
                case "deleted" -> messages.removeIf(m -> m._id().equals(event.data()._id()));
            }
        });

        refreshMessages();
    }

    public void refreshMessages() {
        subscriber.subscribe(messagesApi.getChatMessagesGames(this.gameDto._id()), messages -> Platform.runLater(() -> {
            this.messages.setAll(messages);
            chatList.scrollTo(messages.size() - 1);
        }), throwable -> System.err.println("GroupChatComponent/getChatMessages: " + throwable.getMessage()));
    }


    public void sendMessage() {
        subscriber.subscribe(messagesApi.createMessageGames(this.gameDto._id(), messageField.getText()),
                message ->
                        Platform.runLater(() -> {
                            if (soundService != null) {
                                try {
                                    soundService.play(SEND_MESSAGE);
                                } catch (Exception e) {
                                    System.err.println("Fehler beim Abspielen des Sounds: " + e);
                                }
                            }
                            chatList.scrollTo(messages.size() - 1);
                        }),
                throwable -> System.err.println("GroupChatComponent/createMessage: " + throwable.getMessage()));
        messageField.clear();
    }

    @OnClose
    public void exit() {
        this.rootPane.setVisible(false);
        this.rootPane.setDisable(true);

        if (Objects.nonNull(chatButton)) {
            chatButton.setDisable(false);
            chatButton.setVisible(true);
            if (box != null) {
                box.setVisible(true);
            }
        }
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }

}

