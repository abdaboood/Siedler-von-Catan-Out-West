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
import javafx.scene.control.Button;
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
import java.util.Objects;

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
    public Button exitButton;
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
    Provider<GroupChatMessageComponent> groupChatMessageComponentProvider;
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
        shootImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/weapon.png")).toExternalForm()));

        chatList.setItems(messages);
        chatList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            GroupChatMessageComponent groupChatMessageComponent = groupChatMessageComponentProvider.get();
            groupChatMessageComponent.group = this.group;
            return groupChatMessageComponent;
        }));
    }


    @Override
    public void setItem(@NotNull GameDto gameDto) {
        this.gameDto = gameDto;

        gameMembersApi.getMembers(gameDto._id()).subscribe(listResponse -> {
            if (listResponse.isSuccessful()) {
                Platform.runLater(() -> {
                    assert listResponse.body() != null;
                    for (Member member : listResponse.body()) {
                        members.add(member.userId());
                    }

                    if (members.size() == 1) {
                        createGroup();
                    } else {
                        getGroup();
                    }
                });

            } else {
                assert listResponse.errorBody() != null;
                String errorMessage = listResponse.errorBody().string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println("GroupChatComponent/render: " + message);

            }
        });

        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".members.*.*", Member.class), event -> Platform.runLater(() -> {
            switch (event.suffix()) {
                case "created" -> {
                    members.add(event.data().userId());
                    updateGroup();
                }
                case "updated" -> {
                    members.replaceAll(g -> g.equals(event.data().userId()) ? event.data().userId() : g);
                    updateGroup();
                }
                case "deleted" -> {
                    members.removeIf(g -> g.equals(event.data().userId()));
                    Platform.runLater(() -> {
                        if(!this.group.members().contains(event.data())){
                            System.out.println("element nicht vorhanden");
                        }
                    });
                }
            }
        }));


    }

    private void deleteGroupMember(String member) {
        if (this.group.members().contains(member)) {
            subscriber.subscribe(groupsApi.deleteGroupMember(this.group, member), group1 -> this.group = group1, throwable -> System.out.println("GroupChatComponent/deleteGroupMember : " + throwable.getMessage()));
        }
    }

    private void updateGroup() {
        subscriber.subscribe(groupsApi.updateGroup(this.group, members),
                group -> {
                    this.group = group;
                    System.out.println("Updated: ");
                }, throwable -> System.out.println("GroupChatComponent/updateGroup : " + throwable.getMessage()));
    }

    private void getGroup() {
        Platform.runLater(() -> subscriber.subscribe(groupsApi.getGroupsWithMember(members),
                groups -> {
                    Group chat = groups.stream()
                            .filter(g -> g.name().equals(this.gameDto._id()))
                            .findFirst()
                            .orElse(null);

                    if (chat != null) {
                        this.group = chat;
                        handleMessages();
                        System.out.println("Gruppe gefunden " + group.name());
                    } else {
                        createGroup();
                        System.out.println("Gruppe nicht gefunden");
                    }
                }, throwable -> System.out.println("GroupChatComponent/getGroup : " + throwable.getMessage())));
    }

    private void createGroup() {
        subscriber.subscribe(groupsApi.createGroup(this.gameDto._id(), members),
                group -> {
                    this.group = group;
                    System.out.println("Gruppe erstellt " + group.name());
                    handleMessages();

                    subscriber.subscribe(eventListener.listen("groups." + group._id() + ".*.*", Group.class), event -> {
                        switch (event.suffix()) {
                            case "created", "updated" -> this.group = event.data();
                        }
                    });

                }, throwable -> System.out.println("GroupChatComponent/createGroup : " + throwable.getMessage()));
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

        refreshMessages();
    }

    public void refreshMessages() {
        subscriber.subscribe(messagesApi.getChatMessages(this.group._id()), messages -> Platform.runLater(() -> {
            this.messages.setAll(messages);
            chatList.scrollTo(messages.size() - 1);
        }), throwable -> System.out.println("GroupChatComponent/getChatMessages: " + throwable.getMessage()));
    }


    public void sendMessage() {
        subscriber.subscribe(messagesApi.createMessage(this.group._id(), messageField.getText()), message -> Platform.runLater(() -> chatList.scrollTo(messages.size() - 1)), throwable -> System.out.println("GroupChatComponent/createMessage: " + throwable.getMessage()));
        messageField.clear();
    }

    public void exit() {
        this.rootPane.setVisible(false);
        this.rootPane.setDisable(true);
    }

}

