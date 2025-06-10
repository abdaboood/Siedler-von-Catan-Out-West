package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import jakarta.websocket.OnClose;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Component(view = "GameListCreateGame.fxml")
public class GameListCreateGameComponent extends StackPane {
    public final CompositeDisposable subscriptions = new CompositeDisposable();
    @FXML
    public CheckBox showPasswordCheckBox;
    @FXML
    public TextField visiblePasswordField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public TextField gameNameField;
    public VBox gameBox;
    public StackPane rootPane;
    public StackPane container;

    @Inject
    TokenStorage tokenStorage;
    @Inject
    public GameService gameService;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    public GroupMemberList groupMemberList;
    @Inject
    public GamesApi gamesApi;
    @Inject
    App app;


    @Inject
    public GameListCreateGameComponent() {
    }

    public void returnToGameList() {
        gameBox.setDisable(false);
        gameBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    @OnRender
    public void render() {
        Disposable passwordSub = gameService.getCreateGamePasswordErrorObserver().subscribe(result -> {
            Label label = new Label(result);
            label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            label.getStyleClass().add("errorMessage");
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            pop.setTitle("Create Game Failed");
            Platform.runLater(() -> pop.show(passwordField));
        });

        Disposable usernameSub = gameService.getCreateGameUsernameErrorObserver().subscribe(result -> {
            Label label = new Label(result);
            label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            label.getStyleClass().add("errorMessage");
            PopOver pop = new PopOver(label);
            pop.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
            pop.setTitle("Create Game Failed");
            Platform.runLater(() -> pop.show(gameNameField));
        });

        subscriptions.addAll(passwordSub, usernameSub);
    }


    public void createGame() {
        // comment in to show new lobbyScreen, temporary, as this controller will need to be reworked
        // app.show("/lobbyScreen");

        //TODO: implement create game logic
        if (gameService.isValid(gameNameField.getText(), passwordField.getText())) {
            String name = gameNameField.getText();
            String password = passwordField.getText();
            gamesApi.createGame(name, password).subscribe(response -> {
                if (response.isSuccessful()) {
                    Platform.runLater(() -> {
                        //set ready-status of host on true
                        assert response.body() != null;
                       // pioneersApiService.patchMember(response.body().owner(), response.body()._id(), true, null).subscribe(pathResponse -> {
                        gameMembersApi.patchMember(response.body().owner(), response.body()._id(), false, null).subscribe(pathResponse -> {
                            //if the error-message is needed
                            //if (!pathResponse.isSuccessful()) {
                            //    assert response.errorBody() != null;
                            //    String errorMessage = response.errorBody().string();
                            //    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                            //    String message = error.get("message").getAsString();
                            //}
                        });
                        // switch to lobby
                        gameBox.setDisable(false);
                        gameBox.setEffect(null);
                        this.rootPane.getChildren().remove(this);
                        gameService.setActiveGame(response.body());
                        groupMemberList.setItem(response.body());
                        groupMemberList.container = this.container;
                        groupMemberList.gameDto = response.body();
                        tokenStorage.setGroupMemberList(groupMemberList);
                        Platform.runLater(() -> app.show("/lobbyScreen"));
                    });
                } else {
                    assert response.errorBody() != null;
                    String errorMessage = response.errorBody().string();
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    gameService.getCreateGamePasswordErrorObserver().onNext(message);
                }
            });
        }
    }

    public void showPassword() {
        boolean show = showPasswordCheckBox.isSelected();

        // Toggle visibility
        visiblePasswordField.setVisible(show);
        visiblePasswordField.setManaged(show);

        passwordField.setVisible(!show);
        passwordField.setManaged(!show);

        // Keep fields in sync
        if (show) {
            visiblePasswordField.setText(passwordField.getText());
        } else {
            passwordField.setText(visiblePasswordField.getText());
        }
    }

    @OnDestroy
    public void destroy() {
        subscriptions.dispose();
        subscriptions.clear(); // Disposes all collected subscriptions
        Platform.runLater(() -> {
            if (rootPane != null) {
                rootPane.getChildren().remove(this);
            }
        });
    }

    @OnClose
    public void onClose() {
        // Reset Eingabefelder und UI-Status
        gameNameField.clear();
        passwordField.clear();
        visiblePasswordField.clear();
        showPasswordCheckBox.setSelected(false);

        // UI auf Passwortfeld sichtbar zurücksetzen
        passwordField.setVisible(true);
        passwordField.setManaged(true);
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
    }
}