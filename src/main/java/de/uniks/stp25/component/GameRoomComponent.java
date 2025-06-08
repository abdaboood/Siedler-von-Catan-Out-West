package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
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
import java.util.Objects;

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
    @FXML
    public HBox startButton;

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
    @Inject
    App app;

    @Inject
    Provider<GameMemberComponent> gameMemberComponentProvider;

    @SubComponent
    @Inject
    public GroupChatComponent groupChatComponent;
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

        //create GameMemberComponents
        gamersList.setItems(members);
        gamersList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            GameMemberComponent component = gameMemberComponentProvider.get();
            component.rootPane = this.rootPane;
            component.lobbyBox = this.lobbyBox;
            component.container = this.container;
            component.gameDto = this.gameDto;

            updateStartButton();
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
                    pioneersApiService.patchMember(tokenStorage.getUserId(), gameDto._id(), !result.body().ready()).subscribe(response -> {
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


    @Override
    public void setItem(@NotNull GameDto newGameDto) {
        this.gameDto = newGameDto;

        //connect websocket for members
        subscriber.subscribe(eventListener.listen("games." + newGameDto._id() + ".members.*.*", Member.class), event -> Platform.runLater(() -> {
            switch (event.suffix()) {
                case "created" -> {
                    members.add(event.data());
                    updateStartButton();
                }
                case "updated" -> {
                    members.replaceAll(g -> g.userId().equals(event.data().userId()) ? event.data() : g);
                    updateStartButton();
                }
                case "deleted" -> {
                    members.removeIf(g -> g.userId().equals(event.data().userId()));
                    updateStartButton();
                    if (event.data().userId().equals(tokenStorage.getUserId())) {
                        kickedOutNotification("The Man in Charge kicked you out");
                        this.container.getChildren().remove(this);
                    }
                }
            }
        }));

        //if the host leaves the game and all the members get kicked out, show game-list
        members.addListener((ListChangeListener<? super Member>) change -> {
            if (members.isEmpty()) {
                kickedOutNotification("The Boss left the game");
                this.container.getChildren().remove(this);
            }
        });


        //get Members of the lobby
        pioneersApiService.getMembers(newGameDto._id()).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    members.setAll(response.body());
                    updateStartButton();
                });

            }
            //if the error-message is needed
            else {
                assert response.errorBody() != null;
                String errorMessage = response.errorBody().string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println("GameRoomComponent.setItem/getMembers: " + message);
            }
        }, Throwable::printStackTrace);

    }

    private void kickedOutNotification(String message) {
        Notifications.create()
                .darkStyle()
                .title("KICKED OUT")
                .text(message)
                .position(Pos.BOTTOM_RIGHT)
                .hideAfter(Duration.seconds(2))
                .show();
    }

    @OnDestroy
    public void destroy() {
        gamersList.getItems().clear();
        members.clear();
        subscriber.dispose();
    }

    public boolean updateStartButton() {
        boolean ready = true;
        int count = 0;
        for (Member member : members) {
            if (!member.ready()) {
                ready = false;
            } else {
                count++;
            }
        }

        //ready-players count
        playersNrOnStart.setText(count + " / " + (members.size()));

        //Start-Button
        if (!ready) {
            startButton.setStyle("-fx-background-color:  grey;");
            return false;
        } else {
            startButton.setStyle("-fx-background-color:  #f7bf79;");
            return true;
        }
    }

    public void startGame() {
       //if (updateStartButton() && tokenStorage.getUserId().equals(gameDto.owner())) {
       //    System.out.println("Only the Boss can start the game");
       //}
        System.out.println("Start Game");

        if(Objects.isNull(groupChatComponent)){
            System.out.println("ist Null");
        }

        rootPane.getChildren().add(groupChatComponent);

        groupChatComponent.setItem(this.gameDto);
    }
}
