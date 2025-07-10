package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.*;
import de.uniks.stp25.component.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.fxml.FXML;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import org.controlsfx.control.Notifications;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

@Controller
@Title("Out West - MainScreen")
public class MainScreenController {

    public final AtomicBoolean stopLoader = new AtomicBoolean(false);
    /// / FXML fields
    @FXML
    public HBox soundEffectContainer;
    @FXML
    public StackPane blurGroup;
    @FXML
    public StackPane popupLayer;
    @FXML
    public ImageView background;
    @FXML
    public VBox lobby;
    @FXML
    public MediaView vid;
    @FXML
    public StackPane rootPane;
    @FXML
    public VBox mainBox;
    @FXML
    public VBox onlineUsersList;
    @FXML
    public StackPane container;
    @FXML
    public VBox chatBox;
    @FXML
    public HBox musicContainer;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public App app;
    @Inject
    public EventListener eventListener;
    @Inject
    public GroupsApi groupsApi;
    @Inject
    public MessagesApi messagesApi;
    @Inject
    public UsersApi usersApi;
    @Inject
    public GamesApi gamesApi;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    public Subscriber subscriber;
    /// / SubComponents
    @SubComponent
    @Inject
    public GameListComponent gameListComponent;
    @SubComponent
    @Inject
    public MainScreenSettingsComponent mainScreenSettingsCom;
    @SubComponent
    @Inject
    public LogoutComponent logoutComponent;
    @SubComponent
    @Inject
    public OnlineUserComponent onlineUsersComponent;
    @SubComponent
    @Inject
    public ChatComponent chatComponent;
    @SubComponent
    @Inject
    public MusicSettingComponent musicSettingComponent;
    @SubComponent
    @Inject
    public SoundEffectMuteComponent soundEffectMuteComponent;
    // Subscriptions
    public Disposable userListSubscription;
    // Background loader thread flag
    public Thread loaderThread;


    @Inject
    public MainScreenController() {
    }

    @OnInit
    void init() {
    }


    @OnRender
    void render() {

        MediaPlayer player = Constants.getBackgroundVideo();
        if (player != null) {
            vid.setMediaPlayer(player);
            vid.fitWidthProperty().bind(rootPane.widthProperty());
            vid.fitHeightProperty().bind(rootPane.heightProperty());
            vid.setPreserveRatio(false);
        }


        mainBox.prefHeightProperty().bind(rootPane.heightProperty().multiply(0.6));// z. B. 60%
        mainBox.prefWidthProperty().bind(rootPane.widthProperty().multiply(0.5));

        lobby.prefHeightProperty().bind(rootPane.heightProperty().multiply(0.6));// z. B. 60%
        lobby.prefWidthProperty().bind(rootPane.widthProperty().multiply(0.5));

        gameListComponent.container = this.container;
        this.container.getChildren().add(gameListComponent);

        // OnlineUsers
        onlineUsersList.getChildren().add(onlineUsersComponent);

        onlineUsersComponent.setOnUserDoubleClicked(user -> {
            //todo karim: die if abfrage koennte entfernt werden - der user wird selsbt nicht mehr angezeigt, sicherheitshalber stehen gelassen
            if (Objects.equals(user._id(), tokenStorage.getUserId())) {
                Notifications.create()
                        .title("Error")
                        .text("You cannot chat with yourself. Please select another user.")
                        .showError();
                return;
            }
            chatComponent.handlePrivateChat(user);
        });

        chatComponent.chatBox = this.chatBox;
        this.chatBox.getChildren().add(chatComponent);

        musicContainer.getChildren().add(musicSettingComponent);
        soundEffectContainer.getChildren().add(soundEffectMuteComponent);

    }

    public void logout() {
        logoutComponent.parentPane = this.popupLayer;
        logoutComponent.mainController = this;
        if (!Constants.isRunningInCI()) {
            applyGlobalBlur(true);
        }
        logoutComponent.toFront();
        logoutComponent.requestFocus();
        popupLayer.getChildren().add(logoutComponent);
    }

    public void headToSettings() {
        mainScreenSettingsCom.parentPane = this.popupLayer;
        mainScreenSettingsCom.mainController = this;
        if (!Constants.isRunningInCI()) {
            applyGlobalBlur(true);
        }
        popupLayer.getChildren().add(mainScreenSettingsCom);

    }
    @OnDestroy
    public void destroy() {
        // 1. Subscriber & WebSocket
        subscriber.dispose();

        // 2. Subscriptions
        if (userListSubscription != null && !userListSubscription.isDisposed()) {
            userListSubscription.dispose();
        }

        if (gameListComponent != null) {
            gameListComponent.destroy();
        }

        if (chatComponent != null) {
            chatComponent.destroy();
        }

        if (musicSettingComponent != null) {
            musicSettingComponent.destroy();
        }

        if (onlineUsersComponent != null) {
            onlineUsersComponent.destroy();
        }

        if (logoutComponent != null) {
            logoutComponent.destroy();
        }

        if (mainScreenSettingsCom != null) {
            mainScreenSettingsCom.destroy();
        }

        if (onlineUsersList != null) {
            onlineUsersList.getChildren().remove(onlineUsersComponent);
            onlineUsersList = null;
        }

        if (container != null) {
            container.getChildren().remove(gameListComponent);
        }

        if (chatBox != null) {
            chatBox.getChildren().remove(chatComponent);
        }

        if (musicContainer != null) {
            musicContainer.getChildren().remove(musicSettingComponent);
        }

        if (popupLayer != null) {
            popupLayer.getChildren().clear();
        }

        if (rootPane != null) {
            mainBox.setEffect(null);
            mainBox.setDisable(false);
            rootPane.getChildren().clear();
        }

        stopLoader.set(true);
        if (loaderThread != null && loaderThread.isAlive()) {
            loaderThread.interrupt();
        }
    }

    @OnClose
    public void onClose() {

        if (rootPane.getChildren().contains(mainScreenSettingsCom)) {
            rootPane.getChildren().remove(mainScreenSettingsCom);
            mainBox.setDisable(false);
            mainBox.setEffect(null);
        }
    }

    public void applyGlobalBlur(boolean enable) {
        BoxBlur blur = enable ? new BoxBlur(10, 10, 3) : null;
        blurGroup.setEffect(blur);
        blurGroup.setDisable(enable);
    }
}