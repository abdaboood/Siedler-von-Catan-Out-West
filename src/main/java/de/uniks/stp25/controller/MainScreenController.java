package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.component.ChatComponent;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.MainScreenSettingsComponent;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.ws.EventListener;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Controller
@Title("Out West - MainScreen")
public class MainScreenController {
    //// FXML fields
    @FXML
    public ImageView background;
    @FXML
    public VBox lobby;
    @FXML
    public MediaView vid;
    @FXML
    StackPane rootPane;
    @FXML
    VBox mainBox;
    @FXML
    ListView<User> onlineUsersList;
    @FXML
    StackPane container;
    @FXML
    VBox chatBox;
    @FXML
    ProgressIndicator loadingIndicator;
    @FXML
    HBox musicContainer;


    //// Injections
    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;
    @Inject
    EventListener eventListener;
    @Inject
    Subscriber subscriber;
    @Inject
    PioneersApiService pioneersApiService;


    //// SubComponents
    @SubComponent
    @Inject
    public GameListComponent
            gameListComponent;
    @SubComponent
    @Inject
    public MainScreenSettingsComponent
            mainScreenSettingsCom;
    @SubComponent
    @Inject
    public ChatComponent
            chatComponent;
    @SubComponent
    @Inject
    public MusicSettingComponent musicSettingComponent;

    //// Observable Lists
    private final ObservableList<User> users = FXCollections.observableArrayList();

    @Inject
    public MainScreenController() {
    }

    @SuppressWarnings("BusyWait")
    @OnRender
    void render() {
//        background.setImage(Constants.BACKGROUND_IMAGE);
//        background.fitWidthProperty().bind(rootPane.widthProperty());
//        background.fitHeightProperty().bind(rootPane.heightProperty());
//        background.setPreserveRatio(false);

        vid.setMediaPlayer(Constants.BACKGROUND_VIDEO);
        vid.fitWidthProperty().bind(rootPane.widthProperty());
        vid.fitHeightProperty().bind(rootPane.heightProperty());
        vid.setPreserveRatio(false);


        mainBox.prefHeightProperty().bind(rootPane.heightProperty().multiply(0.6));// z. B. 60%
        mainBox.prefWidthProperty().bind(rootPane.widthProperty().multiply(0.5));

        lobby.prefHeightProperty().bind(rootPane.heightProperty().multiply(0.6));// z. B. 60%
        lobby.prefWidthProperty().bind(rootPane.widthProperty().multiply(0.5));

        gameListComponent.container = this.container;
        this.container.getChildren().add(gameListComponent);

        chatComponent.chatBox = this.chatBox;
        this.chatBox.getChildren().add(chatComponent);

        loadingIndicator.setVisible(true);
        loadingIndicator.setProgress(0);

        musicContainer.getChildren().add(musicSettingComponent);
        // Create a thread for the loading animation
        new Thread(() -> {
            while (loadingIndicator.getProgress() <= 1) {
                Platform.runLater(() -> loadingIndicator.setProgress(loadingIndicator.getProgress() + 0.1));
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // restore interrupt status
                    break; // exit loop if interrupted
                }
            }
        }).start();

        pioneersApiService.getUsers(tokenStorage.getAccessToken()).subscribe(response -> {
            if (response.isSuccessful()) {
                List<User> userList = response.body().stream()
                        .filter(user -> "online".equalsIgnoreCase(user.status()))
                        .collect(Collectors.toList());

                Platform.runLater(() -> users.setAll(userList));
                loadingIndicator.setProgress(1);
                // Optionally hide after delay
                PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
                delay.setOnFinished(e -> loadingIndicator.setVisible(false));
                delay.play();
            } else {
                System.out.println("Fehler beim Laden der User: " + response.code());
            }
        }, throwable ->
                throwable.printStackTrace());

        onlineUsersList.setItems(users);
        onlineUsersList.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.name());
            }
        });

        subscriber.subscribe(eventListener.listen("users.*.*", User.class), event -> {
            switch (event.suffix()) {
                case "created" -> users.add(event.data());
                case "updated" -> {
                    //System.out.println("Update user: " + event.data().name() + " | Status: " + event.data().status() + " | ID: " + event.data()._id());
                    // If the user does not exist, add it
                    if (users.stream().noneMatch(user -> user._id().equals(event.data()._id()))) {
                        users.add(event.data());
                    }
                    users.replaceAll(user -> user._id().equals(event.data()._id()) ? event.data() : user);
                    // Filter out offline users
                    users.removeIf(user -> user.status().equals("offline"));


                }
                case "deleted" -> users.removeIf(user -> user._id().equals(event.data()._id()));
            }
        });


    }

    public void logout() {
        tokenStorage.removeRefreshToken();
        app.show("/authScreen");
    }

    public void headToSettings() {
        mainScreenSettingsCom.rootPane = this.rootPane;
        mainScreenSettingsCom.mainBox = this.mainBox;
        mainBox.setDisable(true);
        mainBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(mainScreenSettingsCom);
    }

    public void onMouseClicked(MouseEvent event) {
        User selectedUser = onlineUsersList.getSelectionModel().getSelectedItem();
        if (event.getClickCount() == 2 && selectedUser != null) {
            if (Objects.equals(selectedUser._id(), tokenStorage.getUserId())) {
                Notifications.create()
                        .title("Error")
                        .text("You cannot chat with yourself. Please select another user.")
                        .showError();
                return;
            }
            chatComponent.handlePrivateChat(selectedUser);
        }
    }
}