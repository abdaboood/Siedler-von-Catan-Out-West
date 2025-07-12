package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.controller.InGameScreenController;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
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

@Component(view = "VictoryPointMain.fxml")
public class VictoryPointMainComponent extends StackPane {
    @FXML
    public StackPane victoryPointMainRoot;
    @FXML
    public Button victoryPointsCloseButton;
    @FXML
    public HBox victoryPointContainer;

    @Inject
    GamesApi gamesApi;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    EventListener eventListener;
    @Inject
    App app;
    @Inject
    Provider<VictoryPointSubComponent> victoryPointSubComponentProvider;
    @Inject
    InGameImageRepository inGameImageRepository;

    @Param("gameId")
    String gameId;
    @Param("parentController")
    InGameScreenController inGameScreenController;

    private int maxVictoryPoints = 0;
    private final CompositeDisposable disposables = new CompositeDisposable();

    @Inject
    public VictoryPointMainComponent() {
        // default constructor
    }

    @OnRender
    public void render() {
        victoryPointsCloseButton.setOnAction(event -> setVisibility(false));
        loadBackground();

        // render Subcomponent for each victoryPoint
        disposables.add(gamesApi.getGame(gameId).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                maxVictoryPoints = response.body().settings().victoryPoints();
                Platform.runLater(this::initSubComponents);
                Platform.runLater(this::initPlayers);
            }
        }));

        // update where players are displayed
        subscriber.subscribe(eventListener.listen("games." + gameId + ".players.*.updated", PlayerDto.class), event -> {
            removePlayer(event.data());
            addPlayer(event.data());
        });
    }

    private void initPlayers() {
        // adds every Player to its victory matching VictoryPointSubComponent
        disposables.add(pioneersApi.getPlayers(gameId).subscribe(listResponse -> {
            if (listResponse.isSuccessful() && listResponse.body() != null) {
                Platform.runLater(() -> listResponse.body().forEach(this::addPlayer));
            }
        }));
    }

    private void removePlayer(PlayerDto player) {
        // looks up where player was before and removes the player from his old victory points
        Optional<Node> result = victoryPointContainer.getChildren().stream().filter(component -> {
            VictoryPointSubComponent pointComponent = (VictoryPointSubComponent) component;
            return pointComponent.hasPlayer(player.userId());
        }).findFirst();
        if (result.isPresent()) {
            VictoryPointSubComponent oldComponent = (VictoryPointSubComponent) result.get();
            oldComponent.removePlayer(player.userId());
        }
    }

    private void addPlayer(PlayerDto player) {
        // If the player has more victory points than the maximum, his points are set to the maximum victory points
        int effectiveVP = (int) Math.min(player.victoryPoints(), maxVictoryPoints);

        // adds player to his new victory points
        Optional<Node> result = victoryPointContainer.getChildren().stream().filter(component -> {
            VictoryPointSubComponent pointComponent = (VictoryPointSubComponent) component;
            return pointComponent.getVictoryPoints() == effectiveVP;
        }).findFirst();
        if (result.isPresent()) {
            VictoryPointSubComponent oldComponent = (VictoryPointSubComponent) result.get();
            oldComponent.addPlayer(player.userId());
        } else {
            throw new RuntimeException("An error has occurred while updating players=" + player.userId() + " victory points. " +
                    "No container for victoryPoints=" + player.victoryPoints() + " was found!");
        }
    }

    private void initSubComponents() {
        // adds an VictoryPointSubComponent for every possible victory point in the game
        for (int victoryPoints = 0; victoryPoints <= maxVictoryPoints; victoryPoints++) {
            VictoryPointSubComponent component = app.initAndRender(victoryPointSubComponentProvider.get(),
                    Map.of("victoryPoints", victoryPoints, "maxVictoryPoints", maxVictoryPoints),
                    subscriber);
            victoryPointContainer.getChildren().add(component);
        }
    }

    private void loadBackground() {
        // loads the background image
        BackgroundImage backgroundImage = new BackgroundImage(
                inGameImageRepository.getVPImage(VP_BACKGROUND_NAME),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(1.0, 1.0, true, true, false, false)
        );
        victoryPointMainRoot.setBackground(new Background(backgroundImage));
    }

    /**
     * sets the visibility of this component and all subcomponents
     *
     * @param isVisible sets visibility true or false
     */
    public void setVisibility(boolean isVisible) {
        this.setVisible(isVisible);
        this.setManaged(isVisible);
        inGameScreenController.applyGlobalBlur(isVisible);
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
        disposables.dispose();
    }
}
