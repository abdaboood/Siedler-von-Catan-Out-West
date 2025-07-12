package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.api.dto.Message;
import de.uniks.stp25.component.*;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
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
import javafx.scene.text.Text;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.START_GAME;

@Controller(view = "LobbyScreen.fxml")
@Title("Out West - LobbyScreen")
public class LobbyScreenController {
    @FXML
    public HBox soundEffectContainer;
    @FXML
    private StackPane root;
    @FXML
    private StackPane rootPaneChat;
    @FXML
    private VBox mainContent;
    @FXML
    public ImageView background;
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
    public HBox hb;
    @FXML
    public Text readyMemberText;
    @FXML
    public Button startButton;
    @FXML
    public ImageView groupLogo;
    @FXML
    public StackPane rootPane;
    @FXML
    public ImageView sad;
    @FXML
    public ImageView happy;
    @FXML
    public ImageView newMessageImageView;

    @Inject
    App app;
    @Inject
    GameService gameService;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    GamesApi gamesApi;
    @Inject
    Subscriber subscriber;
    @Inject
    public EventListener eventListener;
    @Inject
    GameMembersApi gameMembersApi;

    @SubComponent
    @Inject
    public MusicSettingComponent musicSettingComponent;
    @SubComponent
    @Inject
    LeaveLobbyPopupComponent leaveLobbyPopup;
    @SubComponent
    @Inject
    LobbySettingsPopupComponent lobbySettings;
    @SubComponent
    @Inject
    LobbySettingsComponent lobbySettingsComponent;
    @SubComponent
    @Inject
    GroupChatComponent groupChatComponent;
    @SubComponent
    @Inject
    GroupMemberList groupMemberList;
    @SubComponent
    @Inject
    SoundEffectMuteComponent soundEffectMuteComponent;
    @SubComponent
    @Inject
    OwnUserComponent ownUserCom;

    private final CompositeDisposable disposables;
    private final PopOver popOver;

    //_________________________________ ownUserContainer____________________________________
    @Inject
    SoundService soundService;

    @Inject
    public LobbyScreenController() {
        disposables = new CompositeDisposable();
        popOver = new PopOver();
    }

    @Param("activeGame")
    public GameDto gameDto;

    private String currentGameId;

    private int memberNumber;
    private int readyMemberNumber;

    @OnRender
    public void render() {
        background.setImage(Constants.LOBBY_SCREEN_BACKGROUND);
        background.fitHeightProperty().bind(root.heightProperty());
        background.fitWidthProperty().bind(root.widthProperty());
        background.setPreserveRatio(false);

        startButton.setDisable(true);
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

        currentGameId = gameDto._id();

        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".members.*.*", Member.class), event -> Platform.runLater(() -> {
            if ("deleted".equals(event.suffix()) && tokenStorage.getUserId().equals(event.data().userId())) {
                app.show("/mainScreen");
            }
        }));

        // add music player
        musicContainer.getChildren().add(musicSettingComponent);

        // add sound effect mute component
        if (soundEffectMuteComponent != null) {
            soundEffectContainer.getChildren().add(soundEffectMuteComponent);
        }

        // add group logo
        groupLogo.setImage(Constants.LOGO_ICON);

        // implement start button
        startButton.setOnMouseClicked(event -> createPioneers());

        // initialize view
        updateGameView(gameDto);
        updateMemberView();

        // update view to match server info
        subscriber.subscribe(eventListener.listen("games." + currentGameId + ".members.*.*", Member.class), event -> updateMemberView());

        subscriber.subscribe(eventListener.listen("games." + currentGameId + ".updated", GameDto.class), event -> {
            if (event.suffix().equals("updated")) {
                updateGameView(event.data());
            }
        });

        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".updated", GameDto.class), event -> Platform.runLater(() -> {
            gameDto = event.data();

            // show setting button for new host
            boolean isNowHost = gameDto.owner().equals(tokenStorage.getUserId());
            settingsButton.setVisible(isNowHost);

            groupMemberList.setItem(gameDto);
            groupMemberList.refresh();
        }));
    }

    private void updateMemberView() {
        disposables.add(gameMembersApi.getMembers(currentGameId).subscribe(listResponse -> {
            if (listResponse.isSuccessful()) {
                Platform.runLater(() -> {
                    // check if user is host and display features
                    if (!gameDto.owner().equals(tokenStorage.getUserId())) {
                        popOver.hide();
                    }

                    // update member and readyMember number and text
                    memberNumber = Objects.requireNonNull(listResponse.body()).size();
                    readyMemberNumber = (int) listResponse.body().stream().filter(Member::ready).count();
                    readyMemberText.setText(readyMemberNumber + "/" + memberNumber);
                    startButton.setDisable(readyMemberNumber != memberNumber);
                    sad.setVisible(readyMemberNumber != memberNumber);
                    happy.setVisible(readyMemberNumber == memberNumber);

                    boolean allHavePickedColor = listResponse.body().stream().allMatch(member -> member.color() != null && !member.color().isEmpty());
                    boolean hasUniqueColors = listResponse.body().stream().map(Member::color).distinct().count() == listResponse.body().size();
                    boolean noStart = !hasUniqueColors || readyMemberNumber != memberNumber || !allHavePickedColor;
                    startButton.setDisable(noStart);

                    if (noStart) {
                        popOver.setContentNode(new Text("Please make sure all members have picked a unique color and are ready to start the game."));
                        popOver.setHideOnEscape(true);
                        popOver.setArrowLocation(PopOver.ArrowLocation.TOP_CENTER);

                        if (startButton.isVisible() && !startButton.isDisabled()) {
                            popOver.show(startButton);
                        }

                    } else {
                        popOver.hide();
                    }
                });
            }
        }));
    }

    private void updateGameView(GameDto game) {
        Platform.runLater(() -> {
            // check if user is host and display features
            boolean isOwner = game.owner().equals(tokenStorage.getUserId());
            startButton.setVisible(isOwner);
            settingsButton.setVisible(isOwner);

            // update gameName
            lobbynameLabel.setText(game.name());

            // start game
            if (game.started()) {
                startPioneers();
            }
        });
    }

    @OnRender
    public void addGroupChatComponent() {
        rootPaneChat.getChildren().add(groupChatComponent);
        StackPane.setAlignment(groupChatComponent, Pos.TOP_RIGHT);
        groupChatComponent.setItem(gameDto);
        groupChatComponent.chatButton = this.chatButton;
        groupChatComponent.box = this.hb;
        groupChatComponent.rootPane.setVisible(false);
        groupChatComponent.rootPane.setDisable(true);
        newMessageImageView.setVisible(false);

        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".messages.*.*", Message.class), event -> {
            if (event.suffix().equals("created") && !event.data().sender().equals(tokenStorage.getUserId())
                    && !groupChatComponent.rootPane.isVisible()) {
                newMessageImageView.setVisible(true);
            }
        });
    }

    @OnRender
    public void addGameMemberComponent() {
        userListContainer.getChildren().clear();
        groupMemberList.setItem(gameDto);
        userListContainer.getChildren().add(groupMemberList.render());

    }

    @OnRender
    public void addUserComponent() {

        disposables.add(gameMembersApi.getMember(gameDto._id(), tokenStorage.getUserId(), null).subscribe(result -> {
            if (result.isSuccessful()) {
                Platform.runLater(() -> {
                    assert result.body() != null;
                    ownUserCom.setItem(result.body());
                });
            }
        }));
    }

    private void createPioneers() {
        if (lobbySettings.getGameDto() != null) {
            gameDto = lobbySettings.getGameDto();
        }
        gamesApi.patchGame(currentGameId, null, null, null, true, gameDto.settings()).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(this::startPioneers);
            }
        });
    }

    private void startPioneers() {
        if (soundService != null) {
            try {
                soundService.play(START_GAME);
            } catch (Exception e) {
                System.err.println("Fehler beim Abspielen des Sounds: " + e);
            }
        }
        app.show("/inGameScreen", Map.of("gameId", currentGameId, "gameDto", gameDto, "style", InGameImageRepository.TWO_D_STYLE));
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
        newMessageImageView.setVisible(false);

        chatButton.setDisable(true);
        chatButton.setVisible(false);
        hb.setVisible(false);
    }

    @FXML
    public void onSettingsClicked() {
        if (lobbySettings.getGameDto() != null) {
            gameDto = lobbySettings.getGameDto();
        }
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
        // Dispose of RxJava disposables
        disposables.dispose();

        // Dispose of subscribers
        subscriber.dispose();

        // Clear UI components if necessary
        userListContainer.getChildren().clear();
        musicContainer.getChildren().clear();
        rootPaneChat.getChildren().clear();

        // Unsubscribe from event listeners
        // Beispiel: eventListener.unsubscribe();

        // Clear any other resources or listeners
        if (groupChatComponent != null) {
            groupChatComponent.destroy(); // Assuming GroupChatComponent has a destroy method
        }
        if (groupMemberList != null) {
            groupMemberList.destroy(); // Assuming GroupMemberList has a destroy method
        }
        if (leaveLobbyPopup != null) {
            leaveLobbyPopup.cleanup(); // Assuming LeaveLobbyPopupComponent has a cleanup method
        }

        if (musicSettingComponent != null) {
            musicSettingComponent.destroy();
        }
        if (musicContainer != null) {
            musicContainer.getChildren().remove(musicSettingComponent);
        }
    }
}