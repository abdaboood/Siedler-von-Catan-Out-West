package de.uniks.stp25.component;

import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.ToggleSwitch;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.QUESTION_PATH;

@Component(view = "OwnUser.fxml")
public class OwnUserComponent extends VBox implements ReusableItemComponent<Member> {

    String gameId;
    private String memberID;
    boolean readyStatus;
    private final CompositeDisposable disposables;

    @FXML
    ColorPicker colorPicker;
    @FXML
    ImageView meAvatar;
    @FXML
    Label userName;
    @FXML
    ToggleSwitch readyButton;
    @FXML
    public StackPane avatarBackGround;

    @Inject
    public EventListener eventListener;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber;
    @Inject
    public UsersApi usersApi;

    boolean colorPicked;

    // Default constructor for dependency injection
    @Inject
    public OwnUserComponent() {
        colorPicked = false;
        disposables = new CompositeDisposable();
    }

    @OnRender
    void render() {
        // Set initial UI state
        userName.setText("me");
        userName.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        userName.getStyleClass().add("labels");
        userName.setTextFill(Color.BLACK);
        userName.setStyle("-fx-font-size: 30px");
    }


    @FXML
    public void initialize() {
        colorPicker.setOnAction(evt -> {
            Color selectedColor = colorPicker.getValue();
            if (selectedColor != null) {
                applyPickedColor(selectedColor);
            }
        });
        readyButton.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        readyButton.getStyleClass().add("labels");
        readyButton.setStyle("-fx-font-size: 25px;");
        //the ready-Button is disabled as long as the user has not picked a color
        readyButton.setDisable(true);
        readyButton.setOnMouseClicked(this::handleReadyClick);

//        meAvatar.fitWidthProperty().bind(widthProperty().multiply(0.6));
//        meAvatar.fitHeightProperty().bind(heightProperty().multiply(0.3));
    }

    private void applyPickedColor(Color color) {
        String hex = color.toString().replace("0x", "#");
        disposables.add(gameMembersApi.getMembers(gameId).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                disposables.add(gameMembersApi.patchMember(memberID, gameId, null, hex).subscribe(patchResponse -> {
                    if (patchResponse.isSuccessful() && patchResponse.body() != null) {
                        Platform.runLater(() -> updateMember(patchResponse.body()));
                        avatarBackGround.setStyle("-fx-background-color: " + hex + "; -fx-border-color: black; border-width: 3;");

                        //now the user can set his status to ready
                        readyButton.setDisable(false);
                    }
                }, Throwable::printStackTrace));
            }
        }, Throwable::printStackTrace));
    }

    public void handleReadyClick(MouseEvent event) {
        boolean isReady = readyButton.isSelected();

        if (isReady) {
            readyButton.setText("Ready");
            readyButton.setTextFill(Color.GREEN);
            readyButton.lookup(".label").setStyle("-fx-text-fill: green;");
//            readyButton.getStyleClass().add("ready");
//            readyButton.getStyleClass().remove("notReady");
        } else {
            readyButton.setText("Not Ready");
            readyButton.setTextFill(Color.RED);
            readyButton.lookup(".label").setStyle("-fx-text-fill: red;");
//            readyButton.getStyleClass().add("notReady");
//            readyButton.getStyleClass().remove("ready");
        }

        disposables.add(gameMembersApi.patchMember(memberID, gameId, isReady, null).subscribe(patchResponse -> {
            if (patchResponse.isSuccessful() && patchResponse.body() != null) {
                Platform.runLater(() -> updateMember(patchResponse.body()));
            }
        }, Throwable::printStackTrace));
    }

    @Override
    public void setItem(@NotNull Member memberMe) {
        this.gameId = memberMe.gameId();
        this.memberID = memberMe.userId();
        this.readyStatus = memberMe.ready();

        // First REST load: member status
        disposables.add(gameMembersApi.getMember(gameId, tokenStorage.getUserId(), null).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> updateMember(response.body()));
            }
        }, Throwable::printStackTrace));

        // REST load: avatar URL
        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), memberMe.userId()).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> {
                    if (response.body().avatar() != null) {
                        meAvatar.setImage(new Image(response.body().avatar()));
                    } else {
                        meAvatar.setImage(new Image(QUESTION_PATH));
                    }
                });
            }
        }, Throwable::printStackTrace));

        // WebSocket subscription for dynamic updates
        subscriber.subscribe(eventListener.listen("games." + gameId + ".members." + memberID + ".updated", Member.class), evt -> Platform.runLater(() -> updateMember(evt.data())));
    }


    // Updates only UI elements when member data changes
    private void updateMember(Member member) {
        readyButton.setSelected(member.ready());
        readyButton.setText(member.ready() ? "Ready" : "Not Ready");
    }

    @OnDestroy
    public void destroy() {
        // Clean up all subscriptions
        disposables.dispose();
        subscriber.dispose();
    }
}
