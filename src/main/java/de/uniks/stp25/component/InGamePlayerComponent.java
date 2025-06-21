package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.QUESTION_PATH;

@Component(view = "InGamePlayer.fxml")
public class InGamePlayerComponent extends HBox implements ReusableItemComponent<PlayerDto> {

    private final CompositeDisposable disposables = new CompositeDisposable();
    @FXML
    public ImageView avatarImageView;
    @FXML
    public Label playerNameLabel;
    @FXML
    public Label playerNumberLabel;
    @FXML
    public ImageView chestIcon;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    UsersApi usersApi;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    App app;
    @Inject
    Provider<ResourcePopupComponent> popupProvider;
    private String gameId;
    private PlayerDto player;
    private String resourceStyle;
    private Pane bubblePlaceholder;
    private boolean popupVisible = false;
    private ResourcePopupComponent popup;
    private String activePlayerId;

    @Inject
    public InGamePlayerComponent() {
    }

    public void setActivePlayerId(String activePlayerId) {
        this.activePlayerId = activePlayerId;
    }

    public void setOverlayPane(Pane bubblePlaceholder) {
        this.bubblePlaceholder = bubblePlaceholder;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public void setResourceStyle(String style) {
        this.resourceStyle = style;
    }

    @FXML
    public void initialize() {
        chestIcon.setOnMouseEntered(event -> {
            fetchResourcesFromServer();
        });

        chestIcon.setOnMouseExited(event -> {
            hideResourcePopup();
        });
    }

    @Override
    public void setItem(@NotNull PlayerDto playerDto) {
        this.player = playerDto;
        this.setStyle("-fx-background-color: " + playerDto.color() + "; -fx-border-color: black; -fx-padding: 10;");
        playerNumberLabel.setText(" #0");

        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), playerDto.userId()).subscribe(res -> {
            if (res.isSuccessful()) {
                Platform.runLater(() -> {
                    playerNameLabel.setText(Objects.requireNonNull(res.body()).name());
                    if (res.body().avatar() != null) {
                        avatarImageView.setImage(new Image(res.body().avatar()));
                    } else {
                        avatarImageView.setImage(new Image(QUESTION_PATH));
                    }
                });
            }
        }));

        if (player.userId().equals(activePlayerId)) {
            this.setStyle(this.getStyle() + "; -fx-effect: dropshadow(gaussian, yellow, 10, 0.5, 0, 0);");
        } else {
            this.setStyle("-fx-background-color: " + player.color() + "; -fx-border-color: black; -fx-padding: 10;");
        }
    }

    private void fetchResourcesFromServer() {
        if (gameId == null || player == null) {
            return;
        }
        disposables.add(pioneersApi.getPlayer(gameId, player.userId()).subscribe(response -> {
            if (response.isSuccessful()) {
                ResourceDto latestResources = Objects.requireNonNull(response.body()).resources();
                Platform.runLater(() -> {
                    showResourcePopup(latestResources);
                });
            } else {
                System.err.println("[ERROR] Could not load player resources");
            }
        }));
    }

    private void showResourcePopup(ResourceDto resources) {
        if (bubblePlaceholder == null) return;

        if (bubblePlaceholder.getChildren().contains(popup)) {
            return; // Nicht erneut anzeigen, wenn schon offen
        }

        popup = popupProvider.get();
        app.initAndRender(popup);

        popup.setImages(resourceStyle);
        popup.setResources(resources);
        popup.initLiveResourceUpdates(gameId, player.userId());
        bubblePlaceholder.getChildren().clear();
        bubblePlaceholder.getChildren().add(popup);
        popupVisible = true;

        Bounds sceneBounds = chestIcon.localToScene(chestIcon.getBoundsInLocal());
        Point2D localToBubble = bubblePlaceholder.sceneToLocal(sceneBounds.getMinX(), sceneBounds.getMinY());

        double chestCenterY = localToBubble.getY() + sceneBounds.getHeight() / 2 + 24;
        double popupHeight = popup.getPrefHeight();
        double layoutY = chestCenterY - popupHeight / 2;
        double layoutX = localToBubble.getX() + sceneBounds.getWidth() - 200;

        popup.setLayoutX(layoutX);
        popup.setLayoutY(layoutY);

        popup.setOnMouseEntered(e -> popupVisible = true);
        popup.setOnMouseExited(e -> {
            hideResourcePopup();
        });
    }

    private void hideResourcePopup() {
        if (bubblePlaceholder != null && popup != null && bubblePlaceholder.getChildren().contains(popup)) {
            bubblePlaceholder.getChildren().remove(popup);
            popup = null;
            popupVisible = false;
        }
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
    }
}
