package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GroupsApi;
import de.uniks.stp25.api.MessagesApi;
import de.uniks.stp25.api.dto.Group;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.ws.EventListener;
import jakarta.websocket.OnClose;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.List;

import static de.uniks.stp25.service.sound.enums.SoundEffect.RECEIVE_MESSAGE;
import static de.uniks.stp25.service.sound.enums.SoundEffect.SEND_MESSAGE_LOBBY;

@Component(view = "Chat.fxml")
public class ChatComponent extends StackPane {

    /// / Observable lists
    public final ObservableList<Group> groups = FXCollections.observableArrayList();
    public final ObservableList<Message> messages = FXCollections.observableArrayList();
    /// / FXML fields
    @FXML
    public TextField messageField;
    @FXML
    public Button sendMessageButton;
    @FXML
    public ListView<Message> chatList;
    public VBox chatBox;
    @FXML
    public ProgressIndicator loadingIndicator;
    /// / Injections
    @Inject
    public MessagesApi messagesApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;
    public Group currentChatGroup;
    @Inject
    GroupsApi groupsApi;
    @Inject
    Provider<MessageComponent> messageComponentProvider;
    @Inject
    SoundService soundService;
    @Inject
    App app;
    /// / global fields
    private String selectedUserName;


    @Inject
    public ChatComponent() {
    }

    @OnInit
    public void init() {
        subscriber.subscribe(eventListener.listen("groups.*.*", Group.class), event -> {
            switch (event.suffix()) {
                case "created" -> groups.add(event.data());
                case "updated" -> groups.replaceAll(g -> g._id().equals(event.data()._id()) ? event.data() : g);
                case "deleted" -> groups.removeIf(g -> g._id().equals(event.data()._id()));
            }
        });
    }

    @OnRender
    public void render() {
        messageField.setOnAction(event -> {
            if (!sendMessageButton.isDisabled()) {
                sendMessage();
            }
        });
        chatList.setItems(messages);
        chatList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            MessageComponent messageComponent = messageComponentProvider.get();
            messageComponent.otherUserName = selectedUserName;
            messageComponent.group = currentChatGroup;
            return messageComponent;
        }));
    }

    public void sendMessage() {
        String messageBody = messageField.getText();
        subscriber.subscribe(messagesApi.createMessage(currentChatGroup._id(), messageBody), message ->
                Platform.runLater(() -> {
                            if (soundService != null) {
                                try {
                                    soundService.play(SEND_MESSAGE_LOBBY);
                                } catch (Exception e) {
                                    System.err.println("Fehler beim Abspielen des Sounds: " + e);
                                }
                            }
                            chatList.scrollTo(messages.size() - 1);
                        }
                ));
        messageField.clear();
    }

    public void handlePrivateChat(User selectedUser) {
        if (subscriber != null) {
            subscriber.dispose();
        }
        // Disable the send button until a message is entered and a chat is selected
        messageField.textProperty().addListener((observable, oldValue, newValue) -> {
                    sendMessageButton.setDisable(currentChatGroup == null || newValue.isEmpty() || newValue.length() > 2000);
                    if (newValue.length() > 2000) {
                        Notifications.create()
                                .title("Message too long")
                                .text("Your message exceeds the maximum length of 2000 characters.")
                                .hideAfter(Duration.seconds(2))
                                .showWarning();
                    }
                }
        );

        String currentUserId = tokenStorage.getUserId();
        String selectedUserId = selectedUser._id();
        this.selectedUserName = selectedUser.name();
        // Get the private chat that includes the selected user and the current user
        subscriber.subscribe(groupsApi.getGroupsWithMember(selectedUserId), groups -> {
            Group privateChat = groups.stream()
                    .filter(g -> g.members().size() == 2 && g.members().contains(currentUserId) && g.members().contains(selectedUserId))
                    .findFirst()
                    .orElse(null);
            if (privateChat != null) {
                Platform.runLater(() -> loadChat(privateChat));

            } else {
                createPrivateChat(selectedUserId, selectedUserName);
            }
        });
    }

    private void createPrivateChat(String selectedUserId, String selectedUserName) {
        String currentUserId = tokenStorage.getUserId();
        List<String> members = List.of(currentUserId, selectedUserId);
        subscriber.subscribe(
                groupsApi.createGroup(selectedUserName, members),
                group ->
                        Platform.runLater(() ->
                                loadChat(group)));
    }


    @SuppressWarnings("BusyWait")
    public void loadChat(Group privateChat) {
        messages.clear();
        this.currentChatGroup = privateChat;
        // Set the loading indicator
        loadingIndicator.setVisible(true);
        loadingIndicator.setProgress(0);
        if (!Constants.isRunningInCI()) {

            // Create a thread for the loading animation
            new Thread(() -> {
                while (loadingIndicator.getProgress() <= 1) {
                    Platform.runLater(() ->
                            loadingIndicator.setProgress(loadingIndicator.getProgress() + 0.1));
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); // restore interrupt status
                        break; // exit loop if interrupted
                    }
                }
            }).start();
        }

        // Load messages for the selected private chat
        subscriber.subscribe(
                messagesApi.getChatMessages(privateChat._id()),
                loadedMessages -> Platform.runLater(() -> {
                    this.messages.setAll(loadedMessages);
                    loadingIndicator.setProgress(1);
                    PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
                    delay.setOnFinished(e -> loadingIndicator.setVisible(false));
                    delay.play();
                    chatList.scrollTo(messages.size() - 1);
                })
        );
        // Subscribe to message events for the private chat
        subscriber.subscribe(eventListener.listen("groups." + privateChat._id() + ".messages.*.*", Message.class), event -> {
            switch (event.suffix()) {
                case "created" -> {
                    if (messages.stream().noneMatch(m -> m._id().equals(event.data()._id()))) {
                        messages.add(event.data());
                        if (!event.data().sender().equals(tokenStorage.getUserId())) {
                            if (soundService != null) {
                                try {
                                    soundService.play(RECEIVE_MESSAGE);
                                } catch (Exception e) {
                                    System.err.println("Fehler beim Abspielen des Sounds: " + e);
                                }
                            }
                        }
                    }
                    Platform.runLater(() -> chatList.scrollTo(messages.size() - 1));
                }
                case "updated" -> messages.replaceAll(m -> m._id().equals(event.data()._id()) ? event.data() : m);
                case "deleted" -> messages.removeIf(m -> m._id().equals(event.data()._id()));
            }
        });

    }

    @OnDestroy
    public void destroy() {
        if (subscriber != null) {
            subscriber.dispose();
        }
    }

    @OnClose
    public void onClose() {
        loadingIndicator.setVisible(false);
        loadingIndicator.setProgress(0);

        messageField.clear();
        sendMessageButton.setDisable(true);

        messages.clear();
        chatList.setItems(null);

        currentChatGroup = null;
        selectedUserName = null;
    }
}
