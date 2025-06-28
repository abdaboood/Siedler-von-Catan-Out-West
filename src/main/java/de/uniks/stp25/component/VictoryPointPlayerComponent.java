package de.uniks.stp25.component;

import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.service.TokenStorage;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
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
    public VBox victoryPointOffsetContainer;

    @Inject
    UsersApi usersApi;
    @Inject
    TokenStorage tokenStorage;

    @Param("player")
    String playerId;

    private final int OFFSET_VALUE = 60;
    private int currentOffset = 0;

    @Inject
    public VictoryPointPlayerComponent() {

    }

    @OnRender
    public void render() {
        // loads player names and avatars
        usersApi.getUser(tokenStorage.getAccessToken(), playerId).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                victoryPointPlayerNameLabel.setText(response.body().name());
                victoryPointAvatarContainer.setImage(new Image(response.body().avatar()));
            }
        }).dispose();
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
}
