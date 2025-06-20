package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;

@Component
public class GroupMemberList extends ListView<Member> implements ReusableItemComponent<GameDto> {
    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;

    public StackPane container;
    public GameDto gameDto;
    public UserDto userDto;
    public final ObservableList<Member> members = FXCollections.observableArrayList();
    public StackPane rootPane;
    @FXML
    public ListView memberList;

    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    App app;
    private Disposable memberSub;

    @Inject
    Provider<GroupMemberComponent> gameMemberComponentProvider;

    @SubComponent
    @Inject
    public LobbySettingsComponent lobbySettingsCom;
    @SubComponent
    @Inject
    public LeaveLobbyNotifComponent
            leaveLobbyNotifCom;


    @Inject
    public GroupMemberList() {
    }

    @OnInit
    public Parent init() {
        return this;
    }

    @OnRender
    public Parent render() {
        Parent parent = this;
        this.setItems(members);
        this.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            GroupMemberComponent component = gameMemberComponentProvider.get();
            component.container = this.container;
            component.ownerId = this.gameDto.owner();
            //show KickButton if the current-user is the host
            component.owner = tokenStorage.getUserId().equals(this.gameDto.owner());
            component.meUser = tokenStorage.getUserId();
            this.setStyle("-fx-background-color: transparent;\n" +
                    "    -fx-control-inner-background: transparent;\n" +
                    "    -fx-background-insets: 0;\n" +
                    "    -fx-padding: 0;\n" +
                    "    -fx-border-color: transparent;");

            return component;
        }));

        return parent;
    }

    @Override
    public void setItem(@NotNull GameDto gameDto) {
        this.gameDto = gameDto;
        // Cancel previous subscriptions
        if (memberSub != null && !memberSub.isDisposed()) {
            memberSub.dispose();
        }

        // Clear the list to avoid duplicates
        members.clear();

        memberSub = eventListener.listen("games." + gameDto._id() + ".members.*.*", Member.class)
                .subscribe(event -> Platform.runLater(() -> {
                    switch (event.suffix()) {
                        case "created" -> {
                            boolean alreadyPresent = members.stream()
                                    .anyMatch(m -> m.userId().equals(event.data().userId()));
                            if (!alreadyPresent) {
                                members.add(event.data());
                            }
                        }
                        case "updated" ->
                                members.replaceAll(g -> g.userId().equals(event.data().userId()) ? event.data() : g);
                        case "deleted" -> {
                            members.removeIf(g -> g.userId().equals(event.data().userId()));
                            if (event.data().userId().equals(tokenStorage.getUserId())) {
                                app.show("/mainScreen");
                            }
                        }
                    }
                }));

        //get Members of the lobby
        gameMembersApi.getMembers(gameDto._id()).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> members.setAll(response.body()));
            }
        }, Throwable::printStackTrace);
        Platform.runLater(this::refresh);
    }

    public void scrollUp() {
        scrollTo( 0);
    }

    public void scrollDown() {
        scrollTo(members.size()-1);
    }

    @OnDestroy
    public void destroy() {
        this.getItems().clear();
        if (memberSub != null && !memberSub.isDisposed()) {
            memberSub.dispose();
        }
        subscriber.dispose();
    }
}