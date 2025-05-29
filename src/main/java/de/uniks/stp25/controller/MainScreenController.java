package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.component.ChatComponent;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.LogoutComponent;
import de.uniks.stp25.component.MainScreenSettingsComponent;
import de.uniks.stp25.component.OnlineUserComponent;

import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.BoxBlur;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Controller
@Title("Out West - MainScreen")
public class MainScreenController {

    @FXML
    public StackPane rootPane;
    @FXML
    public VBox mainBox;
    @FXML
    public ListView<User> onlineUsersList;
    @FXML
    public StackPane container;
    @FXML
    public VBox chatBox;
    @FXML
    public ProgressIndicator loadingIndicator;

    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public App app;
    @Inject
    public EventListener eventListener;
    @Inject
    public Subscriber subscriber;
    @Inject
    public PioneersApiService pioneersApiService;

    @SubComponent
    @Inject
    public GameListComponent gameListComponent;
    @SubComponent
    @Inject
    public MainScreenSettingsComponent mainScreenSettingsCom;
    @SubComponent
    @Inject
    public ChatComponent chatComponent;

    private final ObservableList<User> users = FXCollections.observableArrayList();

    // Subscriptions
    public Disposable userListSubscription;

    // Background loader thread flag
    public Thread loaderThread;
    public final AtomicBoolean stopLoader = new AtomicBoolean(false);

    @Inject
    public MainScreenController() {
    }

    @SuppressWarnings("BusyWait")
    @OnRender
    void render() {
        gameListComponent.container = this.container;
        this.container.getChildren().add(gameListComponent);


        // OnlineUsers
        userPane.getChildren().setAll(onlineUsersComponent);

        onlineUsersComponent.setOnUserDoubleClicked(user -> {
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

        loadingIndicator.setVisible(true);
        loadingIndicator.setProgress(0);

        loaderThread = new Thread(() -> {
            while (!stopLoader.get() && loadingIndicator.getProgress() <= 1.0) {
                Platform.runLater(() -> {
                    double progress = loadingIndicator.getProgress();
                    if (progress < 1.0) {
                        loadingIndicator.setProgress(progress + 0.1);
                    }
                });
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        loaderThread.start();

        userListSubscription = pioneersApiService.getUsers(tokenStorage.getAccessToken()).subscribe(response -> {
            if (response.isSuccessful()) {
                assert response.body() != null;
                List<User> userList = response.body().stream()
                        .filter(user -> "online".equalsIgnoreCase(user.status()))
                        .collect(Collectors.toList());

                Platform.runLater(() -> users.setAll(userList));
                loadingIndicator.setProgress(1);

                PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
                delay.setOnFinished(e -> loadingIndicator.setVisible(false));
                delay.play();
            } else {
                System.out.println("Error loading users: " + response.code());
            }
        }, Throwable::printStackTrace);

        onlineUsersList.setItems(users);
        onlineUsersList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.name());
            }
        });

        subscriber.subscribe(
                eventListener.listen("users.*.*", User.class),
                event -> {
                    switch (event.suffix()) {
                        case "created" -> users.add(event.data());
                        case "updated" -> {
                            if (users.stream().noneMatch(user -> user._id().equals(event.data()._id()))) {
                                users.add(event.data());
                            }
                            users.replaceAll(user -> user._id().equals(event.data()._id()) ? event.data() : user);
                            users.removeIf(user -> user.status().equals("offline"));
                        }
                        case "deleted" -> users.removeIf(user -> user._id().equals(event.data()._id()));
                    }
                });
    }

    public void logout() {
        logoutComponent.parentPane = this.rootPane;
        logoutComponent.mainRoot = this.mainBox;
        mainBox.setDisable(true);
        mainBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(logoutComponent);

        logoutComponent.setPrefSize(320, 240);
        logoutComponent.setMaxSize(320, 240);
        logoutComponent.setMinSize(320, 240);
    }

    public void headToSettings() {
        mainScreenSettingsCom.rootPane = this.rootPane;
        mainScreenSettingsCom.mainBox = this.mainBox;
        mainBox.setDisable(true);
        mainBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(mainScreenSettingsCom);
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();

        // Remove subcomponents from container
        container.getChildren().remove(gameListComponent);
        chatBox.getChildren().remove(chatComponent);
        rootPane.getChildren().remove(mainScreenSettingsCom);

        // Dispose subscriptions
        if (userListSubscription != null && !userListSubscription.isDisposed()) {
            userListSubscription.dispose();
        }

        // Stop background thread
        stopLoader.set(true);
        if (loaderThread != null && loaderThread.isAlive()) {
            loaderThread.interrupt();
        }

        // Clear list view to free bindings
        onlineUsersList.setItems(null);
        onlineUsersList.setCellFactory(null);

        mainBox.setDisable(false);
        mainBox.setEffect(null);
    }

    @OnClose
    public void onClose() {
        onlineUsersList.getSelectionModel().clearSelection();

        loadingIndicator.setProgress(0);
        loadingIndicator.setVisible(false);

        if (rootPane.getChildren().contains(mainScreenSettingsCom)) {
            rootPane.getChildren().remove(mainScreenSettingsCom);
            mainBox.setDisable(false);
            mainBox.setEffect(null);
        }
    }
}

