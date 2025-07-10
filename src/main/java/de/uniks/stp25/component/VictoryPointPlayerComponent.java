package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;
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
    public Text victoryPointPlayerNameLabel;
    @FXML
    public Pane victoryPointOffsetContainer;
    @FXML
    public StackPane victoryPointIdentityContainer;

    @Inject
    UsersApi usersApi;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    InGameImageRepository inGameImageRepository;

    @Param("player")
    String playerId;

    private final int OFFSET_VALUE = 60;
    private int currentOffset = 0;
    private final CompositeDisposable disposables = new CompositeDisposable();

    @Inject
    public VictoryPointPlayerComponent() {
        // default constructor
    }

    @OnRender
    public void render() {
        // loads player names and avatars
        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), playerId).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> victoryPointPlayerNameLabel.setText(response.body().name()));
                Platform.runLater(() -> {
                    Image avatar;
                    try {
                        avatar = new Image(response.body().avatar());
                    } catch (Exception e) {
                        avatar = inGameImageRepository.getVPImage("default");
                    }
                    initHexagonView(avatar);
                });
            }
        }));
    }

    private void initHexagonView(Image avatar) {
        // creates an even hexagon to contain the avatar image
        Polygon victoryPointAvatarHexContainer = new Polygon();
        double centerX = 66, centerY = 66, radius = 33;

        for (int i = 0; i < 6; i++) {
            double angleRad = Math.toRadians(60 * i + 30);
            double x = centerX + radius * Math.cos(angleRad);
            double y = centerY + radius * Math.sin(angleRad);
            victoryPointAvatarHexContainer.getPoints().addAll(x, y);
        }
        victoryPointAvatarHexContainer.setFill(new ImagePattern(avatar));

        victoryPointIdentityContainer.getChildren().add(1, victoryPointAvatarHexContainer);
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
