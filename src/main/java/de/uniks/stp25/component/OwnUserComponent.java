package de.uniks.stp25.component;

import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.controlsfx.control.ToggleSwitch;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import static org.glassfish.grizzly.http.server.Constants.QUESTION;

@Component(view = "OwnUser.fxml")
public class OwnUserComponent extends VBox implements ReusableItemComponent<Member> {

    String gameId;
    private String memberID;
    boolean readyStatus;
    private final CompositeDisposable disposables = new CompositeDisposable();

    @FXML
    ColorPicker colorPicker;
    @FXML
    ImageView meAvatar;
    @FXML
    Label userName;
    @FXML
    ToggleSwitch readyButton;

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

    // Default constructor for dependency injection
    @Inject
    public OwnUserComponent() {
    }

    @OnRender
    void render() {
        // Set initial UI state
        userName.setText("me");
        userName.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        userName.getStyleClass().add("labels");
        userName.setStyle("-fx-font-size: 15px");
        readyButton.getStyleClass().removeAll("ready", "not-ready");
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
        readyButton.setStyle("-fx-font-size: 9px;");
        readyButton.setOnMouseClicked(this::handleReadyClick);

        meAvatar.fitWidthProperty().bind(widthProperty().multiply(0.6));
        meAvatar.fitHeightProperty().bind(heightProperty().multiply(0.3));
    }

    private void applyPickedColor(Color color) {
        String hex = color.toString().replace("0x", "#");
        System.out.println(hex);

        disposables.add(gameMembersApi.getMembers(gameId).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                boolean isColorUnique = response.body().stream()
                        .noneMatch(member -> member.color() != null && member.color().equals(hex));

                if (isColorUnique) {
                    disposables.add(gameMembersApi.patchMember(memberID, gameId, null, hex).subscribe(patchResponse -> {
                        if (patchResponse.isSuccessful() && patchResponse.body() != null) {
                            Platform.runLater(() -> updateMember(patchResponse.body()));
                        }
                    }, Throwable::printStackTrace));
                } else {
                    Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Color Conflict");
                        alert.setHeaderText("Color already in use");
                        alert.setContentText("Please choose a different color.");
                        alert.showAndWait();
                    });
                }
            }
        }, Throwable::printStackTrace));


    }

    public void handleReadyClick(MouseEvent event) {
        boolean isReady = readyButton.isSelected();
        if (isReady) {
            readyButton.setText("Ready");
        } else {
            readyButton.setText("Not Ready");
            readyButton.getStyleClass().add("not-ready");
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
        gameMembersApi.getMember(gameId, tokenStorage.getUserId(), null).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> updateMember(response.body()));
            }
        }, Throwable::printStackTrace);

        // REST load: avatar URL
        usersApi.getUser(tokenStorage.getAccessToken(), memberMe.userId()).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> {
                    if (!response.body().avatar().equals(null)) {
                        meAvatar.setImage(new Image(response.body().avatar()));
                    } else {
                        // TODO: Set a default avatar image

                    }

                });
            }
        }, Throwable::printStackTrace);

        // WebSocket subscription for dynamic updates
        subscriber.subscribe(eventListener.listen("games." + gameId + ".members." + memberID + ".updated", Member.class), evt -> Platform.runLater(() -> updateMember(evt.data())));
    }


    // Updates only UI elements when member data changes
    private void updateMember(Member member) {
        if (member.ready()) {
            readyButton.setSelected(true);
            readyButton.setText("Ready");
            readyButton.getStyleClass().add("ready");
        } else {
            readyButton.setSelected(false);
            readyButton.setText("Not Ready");
            readyButton.getStyleClass().add("not-ready");
        }
    }

    @OnDestroy
    public void destroy() {
        // Clean up all subscriptions
        disposables.dispose();
        subscriber.dispose();

    }
}
