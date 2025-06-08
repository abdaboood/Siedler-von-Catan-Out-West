package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.GroupsApi;
import de.uniks.stp25.api.MessagesApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Group;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;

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
    public ProgressIndicator loadingIndicator;
    @FXML
    public ImageView background;

    @Inject
    public MessagesApi messagesApi;
    @Inject
    public UsersApi usersApi;
    @Inject
    public GroupsApi groupsApi;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;

    @Inject
    Provider<MessageComponent> messageComponentProvider;
    @Inject
    App app;

    public final ObservableList<Message> messages = FXCollections.observableArrayList();
    public final ObservableList<String> members = FXCollections.observableArrayList();

    public GameDto gameDto;
    public Group group;

    @Inject
    public GroupChatComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        shootImageView.setImage(new Image(Main.class.getResource("icons/weapon.png").toExternalForm()));
        background.setImage(new Image(Main.class.getResource("icons/chat.png").toExternalForm()));

        chatList.setItems(messages);
        chatList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            MessageComponent messageComponent = messageComponentProvider.get();
            messageComponent.otherUserName = "otherUser";
            messageComponent.group = this.group;
            return messageComponent;
        }));
    }


    @Override
    public void setItem(@NotNull GameDto gameDto) {
        this.gameDto = gameDto;

        //connect websocket for members
        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".members.*.*", Member.class), event -> Platform.runLater(() -> {
            switch (event.suffix()) {
                case "created" -> {
                    if(!members.contains(event.data())){
                        members.add(event.data().userId());
                        Platform.runLater(this::updateGroupChat);
                    }
                }
                case "updated" -> {
                    members.replaceAll(g -> g.equals(event.data().userId()) ? event.data().userId() : g);
                    Platform.runLater(this::updateGroupChat);
                }
                case "deleted" -> {
                    members.removeIf(g -> g.equals(event.data().userId()));
                    if (event.data().equals(tokenStorage.getUserId())) {
                        Platform.runLater(this::deleteGroupMemeber);
                    }
                }
            }
        }));

        gameMembersApi.getMembers(gameDto._id()).subscribe(listResponse -> {
            if (listResponse.isSuccessful()) {
                assert listResponse.body() != null;
                for (Member member : listResponse.body()) {
                    members.add(member.userId());
                }

                handleGroupChat();

            } else {
                assert listResponse.errorBody() != null;
                String errorMessage = listResponse.errorBody().string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println("GroupChatComponent/render: " + message);
            }
        });
    }

    private void deleteGroupMemeber() {
        subscriber.subscribe(groupsApi.deleteGroupMember(group, tokenStorage.getUserId()), newGroup -> this.group = newGroup, throwable -> {
            System.out.println("GroupChatComponent/deleteGroupMember: " + throwable.getMessage());
        });
    }

    public void updateGroupChat() {
        subscriber.subscribe(groupsApi.updateGroup(group, members), newGroup -> {
            this.group = newGroup;

            System.out.println(group._id());

        }, throwable -> {
            System.out.println("GroupChatComponent/updateGroupChat: " + throwable.getMessage());
        });

    }

    public void handleGroupChat() {
        subscriber.subscribe(groupsApi.getGroupsWithMember(members), groups -> {
            Group chat = groups.stream()
                    .filter(g -> g.name().equals(gameDto._id()))
                    .findFirst()
                    .orElse(null);
            if (chat != null) {
                this.group = chat;
                handleMessages();
            } else {
                //create a new Group
                subscriber.subscribe(groupsApi.createGroup(gameDto._id(), members), group -> Platform.runLater(() -> {
                    this.group = group;

                    System.out.println(group._id());

                    handleMessages();
                }), throwable -> {
                    System.out.println("Fehler bei GroupChatComponent/Create: " + throwable.getMessage());
                });
            }
        }, throwable -> {
            System.out.println("Fehler bei GroupChatComponent/getGroup: " + throwable.getMessage());
        });

    }

    private void handleMessages() {
        subscriber.subscribe(eventListener.listen("groups." + group._id() + ".messages.*.*", Message.class), event -> {
            switch (event.suffix()) {
                case "created" -> {
                    if (messages.stream().noneMatch(m -> m._id().equals(event.data()._id()))) {
                        messages.add(event.data());
                    }
                    Platform.runLater(() -> chatList.scrollTo(messages.size() - 1));
                }
                case "updated" -> messages.replaceAll(m -> m._id().equals(event.data()._id()) ? event.data() : m);
                case "deleted" -> messages.removeIf(m -> m._id().equals(event.data()._id()));
            }
        });

        subscriber.subscribe(messagesApi.getChatMessages(this.group._id()), messages -> Platform.runLater(() -> {
            this.messages.setAll(messages);
            chatList.scrollTo(messages.size() - 1);
        }), throwable -> {
            System.out.println("GroupChatComponent/getChatMessages: " + throwable.getMessage());
        });
    }


    public void sendMessage() {
        subscriber.subscribe(messagesApi.createMessage(this.group._id(), messageField.getText()), message -> {
            Platform.runLater(() -> chatList.scrollTo(messages.size() - 1));
        }, throwable -> {
            System.out.println("GroupChatComponent/createMessage: " + throwable.getMessage());
        });
        messageField.clear();

    }
}
