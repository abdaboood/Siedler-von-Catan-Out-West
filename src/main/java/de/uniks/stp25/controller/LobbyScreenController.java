package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.component.GroupChatComponent;
import de.uniks.stp25.component.GroupMemberList;
import de.uniks.stp25.component.LeaveLobbyPopupComponent;
import de.uniks.stp25.component.OwnUserComponent;
import de.uniks.stp25.component.LobbySettingsPopupComponent;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

@Controller(view = "LobbyScreen.fxml")
@Title("Out West - LobbyScreen")
public class LobbyScreenController {
    @FXML
    private StackPane root;
    @FXML
    private StackPane rootPaneChat;
    @FXML
    private VBox mainContent;
    @FXML
    public ImageView background;
    @FXML
    public MediaView vid;
    @FXML
    public HBox musicContainer;
    @FXML
    public Label lobbynameLabel;
    @FXML
    public Button settingsButton;
    @FXML
    public Button leaveButton;
    @FXML
    public VBox userListContainer;
    @FXML
    public VBox userContainer;
    @FXML
    public Button chatButton;
    @FXML
    public Text readyMemberText;
    @FXML
    public Button startButton;
    @FXML
    public ImageView groupLogo;

    @Inject
    App app;
    @Inject
    public Subscriber subscriber;

    @Inject
    public EventListener eventListener;

    @Inject
    public TokenStorage tokenStorage;
    @SubComponent
    @Inject
    LeaveLobbyPopupComponent leaveLobbyPopup;
    @SubComponent
    @Inject
    LobbySettingsPopupComponent lobbySettings;
    @Inject
    GameService gameService;

    public GameDto gameDto;

    //_________________________________ ownUserContainer____________________________________
    @SubComponent
    @Inject
    OwnUserComponent ownUserCom;
    //_________________________________ ownUserContainer____________________________________

    @Inject
    public LobbyScreenController() {
    }

    @OnRender
    public void render() {

        //_________________________________ ownUserContainer____________________________________
        this.userContainer.getChildren().add(ownUserCom);
        VBox.setVgrow(ownUserCom, Priority.ALWAYS);
        ownUserCom.setMaxWidth(Double.MAX_VALUE);
        ownUserCom.setMaxHeight(Double.MAX_VALUE);
        ownUserCom.prefWidthProperty().bind(userContainer.widthProperty());
        ownUserCom.prefHeightProperty().bind(userContainer.heightProperty());
        //_________________________________ ownUserContainer____________________________________

    }

    @OnRender
    public void setupRender() {
        this.gameDto = gameService.getActiveGame();
        // visible setting only for host
        if (gameDto != null && gameDto.owner().equals(tokenStorage.getUserId())) {
            settingsButton.setVisible(true);
        } else {
            settingsButton.setVisible(false);
        }

        if (gameDto != null) {
            subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".members.*.*", Member.class), event -> Platform.runLater(() -> {
                if ("deleted".equals(event.suffix()) && tokenStorage.getUserId().equals(event.data().userId())) {
                    app.show("/mainScreen");
                }
            }));
        }
        subscriber.subscribe(
                eventListener.listen("games." + gameDto._id() + ".updated", GameDto.class),
                event -> Platform.runLater(() -> {
                    GameDto updatedGame = event.data();
                    gameDto = updatedGame;

                    // show setting button for new host
                    boolean isNowHost = gameDto.owner().equals(tokenStorage.getUserId());
                    settingsButton.setVisible(isNowHost);

                    GroupMemberList memberList = tokenStorage.getGroupMemberList();
                    memberList.setItem(gameDto);
                    memberList.refresh();
                })
        );

    }

    @OnRender
    public void addGroupChatComponent() {
        rootPaneChat.getChildren().add(groupChatComponent);
        groupChatComponent.setItem(gameDto);
        groupChatComponent.chatButton = this.chatButton;
        groupChatComponent.rootPane.setVisible(false);
        groupChatComponent.rootPane.setDisable(true);
    }

    @OnRender
    public void addGameMemberComponent() {
        // TODO Implement and show the GroupMemberList in the userListContainer
        userListContainer.getChildren().clear();
        GroupMemberList memberlist = tokenStorage.getGroupMemberList();
        memberlist.setItem(gameDto);
        userListContainer.getChildren().add(memberlist.render());
    }

    @OnRender
    public void addUserComponent() {
        // TODO Implement and show the Component showing the own user and his options

        //_________________________________ ownUserContainer____________________________________
        gameMembersApi.getMember(gameDto._id(), tokenStorage.getUserId()).subscribe(result -> {
            if (result.isSuccessful()) {
                Platform.runLater(() -> {

                    ownUserCom.setItem(result.body());
                });
            }
        });
        //_________________________________ ownUserContainer____________________________________
    }

    @OnRender
    public void addMusicComponent() {
        // TODO add the MusicSettingsComponent
    }

    @FXML
    public void onLeaveClicked() {
        mainContent.setDisable(true);
        mainContent.setEffect(new GaussianBlur(15));

        leaveLobbyPopup.setGameDto(gameDto);
        leaveLobbyPopup.mainBox = mainContent;
        if (!root.getChildren().contains(leaveLobbyPopup)) {
            StackPane.setAlignment(leaveLobbyPopup, Pos.CENTER);
            root.getChildren().add(leaveLobbyPopup);
        }
        leaveLobbyPopup.toFront();
    }


    public void onChatButtonClicked() {
        groupChatComponent.rootPane.setVisible(true);
        groupChatComponent.rootPane.setDisable(false);

        chatButton.setDisable(true);
        chatButton.setVisible(false);
    }

    @FXML
    public void onSettingsClicked() {
        mainContent.setDisable(true);
        mainContent.setEffect(new GaussianBlur(15));

        lobbySettings.setGameDto(gameDto);
        lobbySettings.mainBox = mainContent;

        if (!root.getChildren().contains(lobbySettings)) {
            StackPane.setAlignment(lobbySettings, Pos.CENTER);
            root.getChildren().add(lobbySettings);
        }
        lobbySettings.toFront();

    }

    @OnDestroy
    public void cleanup() {
        subscriber.dispose();
    }
}

