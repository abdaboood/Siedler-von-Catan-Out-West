package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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

@Component(view = "GameRoom.fxml")
public class GameRoomComponent extends StackPane implements ReusableItemComponent<GameDto> {

    @FXML
    public ListView<Member> gamersList;
    @FXML
    public Label playersNrOnStart;
    @FXML
    public StackPane rootPane;
    @FXML
    public VBox lobbyBox;
    @FXML
    public Button readyButton;

    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;

    public StackPane container;
    public GameDto gameDto;
    public final ObservableList<Member> members = FXCollections.observableArrayList();
    @Inject
    public PioneersApiService pioneersApiService;
    @Inject
    public TokenStorage tokenStorage;

    //_________________________________ ownUserContainer____________________________________
    @SubComponent
    @Inject
    OwnUserComponent ownUserCom;
    //_________________________________ ownUserContainer____________________________________

    @Inject
    App app;

    @Inject
    Provider<GameMemberComponent> gameMemberComponentProvider;

    @SubComponent
    @Inject
    public LobbySettingsComponent lobbySettingsCom;
    @SubComponent
    @Inject
    public LeaveLobbyNotifComponent
            leaveLobbyNotifCom;


    @Inject
    public GameRoomComponent() {
    }

    @OnInit
    public Parent init() {
        return this;
    }

    @OnRender
    public Parent render() {
        Parent parent = this;

        //_________________________________ ownUserContainer____________________________________
        this.lobbyBox.getChildren().add(ownUserCom);
        //_________________________________ ownUserContainer____________________________________

        gamersList.setItems(members);
        gamersList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            GameMemberComponent component = gameMemberComponentProvider.get();
            component.rootPane = this.rootPane;
            component.lobbyBox = this.lobbyBox;
            component.container = this.container;
            component.ownerId = this.gameDto.owner();
            //show KickButton if current-user is the host
            component.owner = tokenStorage.getUserId().equals(gameDto.owner());
            return component;
        }));

        return parent;
    }

    public void headToSettings() {
        lobbySettingsCom.rootPane = this.rootPane;
        lobbySettingsCom.lobbyBox = this.lobbyBox;
        lobbyBox.setDisable(true);
        lobbyBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(lobbySettingsCom);
    }

    public void leaveLobby() {
        leaveLobbyNotifCom.rootPane = this.rootPane;
        leaveLobbyNotifCom.lobbyBox = this.lobbyBox;
        leaveLobbyNotifCom.gameDto = this.gameDto;
        // pass the container to the leaveLobbyNotifCom
        leaveLobbyNotifCom.container = this.container;

        lobbyBox.setDisable(true);
        lobbyBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(leaveLobbyNotifCom);
    }

    public void ReadyButton() {
        pioneersApiService.getMember(gameDto._id(), tokenStorage.getUserId()).subscribe(result -> {
            if (result.isSuccessful()) {
                Platform.runLater(() -> {
                    assert result.body() != null;
                    if (!result.body().ready()) {
                        readyButton.setText("Not Ready");
                        readyButton.setStyle("-fx-background-color:  #d62d30");
                    } else {
                        readyButton.setText("Ready");
                        readyButton.setStyle("-fx-background-color:  #8a5d0a");
                    }

                    //change ready status
                    pioneersApiService.patchMember(tokenStorage.getUserId(), gameDto._id(), !result.body().ready(), null).subscribe(response -> {
                        //if the error-message is needed
                        //if (!response.isSuccessful()) {
                        //    assert response.errorBody() != null;
                        //    String errorMessage = response.errorBody().string();
                        //    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                        //    String message = error.get("message").getAsString();
                        //}
                    }, Throwable::printStackTrace);
                });

            }
        });

    }

    public void startGame() {
    }


    @Override
    public void setItem(@NotNull GameDto gameDto) {
        //connect websocket
        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".members.*.*", Member.class), event -> Platform.runLater(() -> {
            switch (event.suffix()) {
                case "created" -> members.add(event.data());
                case "updated" -> members.replaceAll(g -> g.userId().equals(event.data().userId()) ? event.data() : g);
                case "deleted" -> {
                    members.removeIf(g -> g.userId().equals(event.data().userId()));
                    if (event.data().userId().equals(tokenStorage.getUserId())) {
                        this.container.getChildren().remove(this);
                    }
                }
            }
        }));

        //get Members of the lobby
        pioneersApiService.getMembers(gameDto._id()).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> members.setAll(response.body()));
            }
            //if the error-message is needed
            //else {
            //    assert response.errorBody() != null;
            //    String errorMessage = response.errorBody().string();
            //    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
            //    String message = error.get("message").getAsString();
            //}
        }, Throwable::printStackTrace);

        //_________________________________ ownUserContainer____________________________________
        pioneersApiService.getMember(gameDto._id(), tokenStorage.getUserId()).subscribe(result -> {
            if (result.isSuccessful()) {
                Platform.runLater(() -> {
                    ownUserCom.setItem(result.body());

                });
            }
        });
        //_________________________________ ownUserContainer____________________________________
    }

    @OnDestroy
    public void destroy() {
        gamersList.getItems().clear();
        subscriber.dispose();
    }
}
