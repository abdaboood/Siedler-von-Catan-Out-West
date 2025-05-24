package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.Group;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.List;

@Component(view = "Chat.fxml")
public class ChatComponent extends StackPane {
    //// FXML fields
    @FXML
    TextField messageField;
    @FXML
    ListView<Message> chatList;
    public VBox chatBox;
    @FXML
    ProgressIndicator loadingIndicator;

    //// Injections
    @Inject
    PioneersApiService pioneerApiService;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    Subscriber subscriber;
    @Inject
    EventListener eventListener;

    @Inject
    Provider<MessageComponent> messageComponentProvider;
    @Inject
    App app;

    //// Observable lists
    private final ObservableList<Group> groups = FXCollections.observableArrayList();
    private final ObservableList<Message> messages = FXCollections.observableArrayList();

    //// global fields
    private String selectedUserName;
    private Group currentChatGroup;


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

    public void sendMessage() {
        if (currentChatGroup == null) {
            // TODO: Show a notification or alert to the user
            return;
        } else if (messageField.getText() == null || messageField.getText().isEmpty()) {
            //TODO: Show a notification or alert to the user
            return;
        }
        String messageBody = messageField.getText();
        subscriber.subscribe(pioneerApiService.createMessage(currentChatGroup._id(), messageBody), message -> {
            Platform.runLater(() -> {
                messages.add(message);
                chatList.scrollTo(messages.size() - 1);
            });
        });
        messageField.clear();
    }

    public void handlePrivateChat(User selectedUser) {
        String currentUserId = tokenStorage.getUserId();
        String selectedUserId = selectedUser._id();
        this.selectedUserName = selectedUser.name();

        subscriber.subscribe(pioneerApiService.getGroupsWithMember(selectedUserId), groups -> {
            Group privateChat = groups.stream()
                    .filter(g -> g.members().size() == 2 && g.members().contains(currentUserId))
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
                pioneerApiService.createGroup(selectedUserName, members),
                group -> {
                    Platform.runLater(() -> loadChat(group));
                }
        );
    }

    private void loadChat(Group privateChat) {
        this.currentChatGroup = privateChat;
        loadingIndicator.setVisible(true);
        loadingIndicator.setProgress(0);
        messages.clear();

        // Create a thread for the loading animation
        new Thread(() -> {
            while (loadingIndicator.getProgress() <= 1) {
                Platform.runLater(() -> {
                    loadingIndicator.setProgress(loadingIndicator.getProgress() + 0.1);
                });

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();

        subscriber.subscribe(eventListener.listen("groups." + privateChat._id() + ".messages.*", Message.class), event -> {
            switch (event.suffix()) {
                case "created" -> messages.add(event.data());
                case "updated" -> messages.replaceAll(m -> m._id().equals(event.data()._id()) ? event.data() : m);
                case "deleted" -> messages.removeIf(m -> m._id().equals(event.data()._id()));
            }
        });
        subscriber.subscribe(pioneerApiService.getChatMessages(privateChat._id()).subscribe(
                messages -> Platform.runLater(() -> {this.messages.setAll(messages);
            // Complete the loading animation
            loadingIndicator.setProgress(1);
            // Optionally hide after delay
            PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
            delay.setOnFinished(e -> loadingIndicator.setVisible(false));
            delay.play();})
        ));

        chatList.setItems(messages);
        chatList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            MessageComponent messageComponent = messageComponentProvider.get();
            messageComponent.otherUserName = selectedUserName;
            return messageComponent;
        }));
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}
