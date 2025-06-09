package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApiService;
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
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.ToggleSwitch;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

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
    @FXML
    Label colorPrompt;

    @Inject
    public EventListener eventListener;
    @Inject
    public PioneersApiService pioneersApiService;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public Subscriber subscriber; // Real-time subscriber

    // Default constructor for dependency injection
    @Inject
    public OwnUserComponent() {
    }

    @FXML
    public void initialize() {
        colorPrompt.setVisible(true);
        colorPicker.setOnAction(evt -> colorPrompt.setVisible(false));
        colorPicker.valueProperty().addListener((obs, old, value) -> {
            if (value != null) {
                colorPrompt.setVisible(false);
            }
        });


        colorPicker.setOnAction(evt -> {
            System.out.println("Color selected: " + colorPicker.getValue());
            Color selectedColor = colorPicker.getValue();
            if (selectedColor != null) {
                applyPickedColor(selectedColor);
            }
        });

        readyButton.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        readyButton.getStyleClass().add("labels");
        readyButton.setStyle("-fx-font-size: 9px;");
        readyButton.setOnMouseClicked(this::handleReadyClick);
    }

    private void applyPickedColor(Color color) {
        String hex = color.toString().replace("0x", "#");
        System.out.println(hex);

        disposables.add(pioneersApiService.patchMember(memberID, gameId, null, hex).subscribe(patchResponse -> {
            if (patchResponse.isSuccessful() && patchResponse.body() != null) {
                System.out.println("Color updated: " + patchResponse.body());
                Platform.runLater(() -> updateMember(patchResponse.body()));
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

        disposables.add(pioneersApiService.patchMember(memberID, gameId, isReady, null).subscribe(patchResponse -> {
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

        // Set initial UI state
        userName.setText("me");
        userName.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        userName.getStyleClass().add("labels");
        userName.setStyle("-fx-font-size: 15px");
        readyButton.getStyleClass().removeAll("ready", "not-ready");

        // First REST load: member status
        pioneersApiService.getMember(gameId, tokenStorage.getUserId()).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> updateMember(response.body()));
            }
        }, Throwable::printStackTrace);

        // REST load: avatar URL
        pioneersApiService.getUser(tokenStorage.getAccessToken(), memberMe.userId()).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> meAvatar.setImage(new Image(response.body().avatar())));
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
