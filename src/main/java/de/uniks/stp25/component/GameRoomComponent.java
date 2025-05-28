package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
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
    ListView<Member> gamersList;
    @FXML
    Label playersNrOnStart;
    @FXML
    StackPane rootPane;
    @FXML
    VBox lobbyBox;
    @FXML
    Button readyButton;
    @FXML
    ImageView userImageView;
    @FXML
    ImageView readyImageView;

    @Inject
    public Subscriber subscriber;
    @Inject
    public EventListener eventListener;

    public StackPane container;
    public GameDto gameDto;
    public final ObservableList<Member> members = FXCollections.observableArrayList();
    private Parent parent;
    private String owner;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;

    @Inject
    Provider<GameMemberComponent> gameMemberComponentProvider;

    @SubComponent
    @Inject
    LobbySettingsComponent lobbySettingsCom;
    @SubComponent
    @Inject
    LeaveLobbyNotifComponent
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
        this.parent = this;

        gamersList.setItems(members);
        gamersList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            GameMemberComponent component = gameMemberComponentProvider.get();
            component.rootPane = this.rootPane;
            component.lobbyBox = this.lobbyBox;
            component.container = this.container;
            component.ownerId = this.gameDto.owner();
            //show KickButton if current-user is the host
            if (tokenStorage.getUserId().equals(gameDto.owner())) {
                component.owner = true;
            } else {
                component.owner = false;
            }
            return component;
        }));

        return this.parent;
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
                    if (!result.body().ready()) {
                        readyButton.setText("Not Ready");
                        readyButton.setStyle("-fx-background-color:  #d62d30");
                    } else {
                        readyButton.setText("Ready");
                        readyButton.setStyle("-fx-background-color:  #8a5d0a");
                    }

                    //change ready status
                    pioneersApiService.patchMember(tokenStorage.getUserId(), gameDto._id(), !result.body().ready()).subscribe(response -> {
                        if (!response.isSuccessful()) {
                            String errorMessage = response.errorBody().string();
                            JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                            String message = error.get("message").getAsString();
                            System.out.println(message);
                        }
                    }, throwable -> {
                        throwable.printStackTrace();
                    });
                });

            }
        });

    }

    public void startGame() {
    }


    @Override
    public void setItem(@NotNull GameDto gameDto) {
        userImageView.setImage(new Image(Constants.USER_PATH, true));
        readyImageView.setImage(new Image(Constants.READY_PATH, true));

        //connect websocket
        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".members.*.*", Member.class), event -> {
            Platform.runLater(() -> {
                switch (event.suffix()) {
                    case "created" -> members.add(event.data());
                    case "updated" ->
                            members.replaceAll(g -> g.userId().equals(event.data().userId()) ? event.data() : g);
                    case "deleted" -> {
                        members.removeIf(g -> g.userId().equals(event.data().userId()));
                        if(event.data().userId().equals(tokenStorage.getUserId())){
                            this.container.getChildren().remove(this);
                        }
                    }
                }
            });
        });

        //get Members of the lobby
        pioneersApiService.getMembers(gameDto._id()).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    members.setAll(response.body());
                });
            } else {
                String errorMessage = response.errorBody().string();
                JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println(message);
            }
        }, throwable -> {
            throwable.printStackTrace();
        });
    }
}
