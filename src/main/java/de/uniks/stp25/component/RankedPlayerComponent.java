package de.uniks.stp25.component;

import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.Map;

@Component(view = "RankedPlayer.fxml")
public class RankedPlayerComponent extends HBox implements ReusableItemComponent<PlayerDto> {
    public Map<PlayerDto, Integer> playerRanks;
    @FXML
    Label playerRankingNumber;
    @FXML
    HBox playerContainer;
    @FXML
    ImageView playerAvatar;
    @FXML
    Label playerName;
    @FXML
    ImageView trophy2;
    @FXML
    Label playerFinalPoints;
    @FXML
    ImageView trophy1;
    @Inject
    Subscriber subscriber;
    @Inject
    UsersApi usersApi;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    InGameImageRepository inGameImageRepository;

    @Inject
    public RankedPlayerComponent() {
    }

    @Override
    public void setItem(@NotNull PlayerDto player) {
        if (playerRanks != null) {
            Integer rank = playerRanks.get(player);
            if (rank != null) {
                playerRankingNumber.setText(playerRanks.get(player) + ".");
                if (playerRanks.get(player) == 1) {
                    trophy1.setVisible(true);
                    trophy2.setVisible(true);
                } else {
                    trophy1.setVisible(false);
                    trophy2.setVisible(false);
                }
            }
        }
        subscriber.subscribe(usersApi.getUser(tokenStorage.getAccessToken(), player.userId()), response -> {
            if (response.isSuccessful() && response.body() != null) {
                Platform.runLater(() -> {
                    playerName.setText(response.body().name());
                    try {
                        playerAvatar.setImage(new Image(response.body().avatar()));
                    } catch (Exception e) {
                        playerAvatar.setImage(inGameImageRepository.getDEFAULT());
                    }
                });
            } else {
                System.err.println("Failed to get user with code: " + response.code());
            }
        });
        int playerFinalPointsValue = (int) player.victoryPoints();
        playerFinalPoints.setText(playerFinalPointsValue + "");
        playerContainer.setStyle("-fx-background-color: " + player.color());
    }


    @OnDestroy
    public void onDestroy() {
        if (subscriber != null) {
            subscriber.dispose();
        }
    }
}
