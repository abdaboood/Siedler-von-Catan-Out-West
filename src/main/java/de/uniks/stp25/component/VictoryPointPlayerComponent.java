package de.uniks.stp25.component;

import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Inject;

@Component(view = "VictoryPointPlayer.fxml")
public class VictoryPointPlayerComponent extends VBox {
    @FXML
    public VBox victoryPointPlayerRoot;
    @FXML
    public ImageView victoryPointAvatarContainer;
    @FXML
    public Label victoryPointPlayerNameLabel;
    @FXML
    public Pane victoryPointOffsetContainer;

    @Inject
    UsersApi usersApi;
    @Inject
    TokenStorage tokenStorage;

    @Param("player")
    String playerId;

    private final int OFFSET_VALUE = 60;
    private int currentOffset = 0;
    private final CompositeDisposable disposables = new CompositeDisposable();

    @Inject
    public VictoryPointPlayerComponent() {

    }

    @OnRender
    public void render() {
        // loads player names and avatars
        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), playerId).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> victoryPointPlayerNameLabel.setText(response.body().name()));
                Platform.runLater(() -> victoryPointAvatarContainer.setImage(new Image(response.body().avatar())));
            }
        }));
    }

    /**
     * increases the offset of the component from the lower border by a specific value
     */
    public void increaseOffset() {
        currentOffset += OFFSET_VALUE;
        victoryPointOffsetContainer.setPrefHeight(currentOffset);
    }

    /**
     * decreases the offset of the component from the lower border by a specific value
     */
    public void decreaseOffset() {
        currentOffset -= OFFSET_VALUE;
        victoryPointOffsetContainer.setPrefHeight(currentOffset);
    }

    public String getPlayerId() {
        return playerId;
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
    }
}
