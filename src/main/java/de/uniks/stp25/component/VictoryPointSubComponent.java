package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Map;
import java.util.Optional;

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "VictoryPointSub.fxml")
public class VictoryPointSubComponent extends VBox {
    @FXML
    public VBox victoryPointSubRoot;
    @FXML
    public StackPane victoryPointPlayerContainer;
    @FXML
    public ImageView victoryPointImageView;
    @FXML
    public Label victoryPointNumberLabel;

    @Inject
    Provider<VictoryPointPlayerComponent> victoryPointPlayerComponentProvider;
    @Inject
    Subscriber subscriber;
    @Inject
    App app;
    @Inject
    InGameImageRepository inGameImageRepository;

    @Param("victoryPoints")
    int victoryPoints;
    @Param("maxVictoryPoints")
    int maxVictoryPoints;

    @Inject
    public VictoryPointSubComponent() {
        // default constructor
    }

    @OnRender
    public void render() {
        // sets image and text for the component
        victoryPointNumberLabel.setText(String.valueOf(victoryPoints));
        if (victoryPoints == 0) {
            victoryPointImageView.setImage(inGameImageRepository.getVPImage(VP_START_NAME));
        } else if (victoryPoints == maxVictoryPoints) {
            victoryPointImageView.setImage(inGameImageRepository.getVPImage(VP_TARGET_NAME));
        } else {
            victoryPointImageView.setImage(inGameImageRepository.getVPImage(VP_ARROW_NAME));
        }
    }

    /**
     * adds an VictoryPointPlayerComponent of the given playerId and updates the offset of the other components
     * @param playerId the id of the added player
     */
    public void addPlayer(String playerId) {
        for (Node component : victoryPointPlayerContainer.getChildren()) {
            VictoryPointPlayerComponent playerComponent = (VictoryPointPlayerComponent)component;
            playerComponent.increaseOffset();
        }
        VictoryPointPlayerComponent component = app.initAndRender(victoryPointPlayerComponentProvider.get(),
                Map.of("player", playerId),
                subscriber);
        victoryPointPlayerContainer.getChildren().add(component);
    }

    /**
     * removes an VictoryPointPlayerComponent of the given playerId and updates the offset of the other components
     * @param playerId the id of the removed player
     */
    public void removePlayer(String playerId) {
        for (Node component : victoryPointPlayerContainer.getChildren()) {
            VictoryPointPlayerComponent playerComponent = (VictoryPointPlayerComponent)component;
            if (playerComponent.getPlayerId().equals(playerId)) {
                victoryPointPlayerContainer.getChildren().remove(component);
                return;
            }
            playerComponent.decreaseOffset();
        }
    }

    /**
     * looks if the component displays the searched player
     * @param playerId the id of the searched player
     * @return returns true if the player is displayed by the component returns false otherwise
     */
    public boolean hasPlayer(String playerId) {
        Optional<Node> result = victoryPointPlayerContainer.getChildren().stream().filter(component -> {
            VictoryPointPlayerComponent playerComponent = (VictoryPointPlayerComponent) component;
            return playerComponent.getPlayerId().equals(playerId);
        }).findAny();
        return result.isPresent();
    }

    public int getVictoryPoints() {
        return victoryPoints;
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}
