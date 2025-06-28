package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Map;
import java.util.Optional;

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
    Subscriber subscriber;
    @Inject
    EventListener eventListener;
    @Inject
    App app;

    @Inject
    Provider<VictoryPointSubComponent> victoryPointSubComponentProvider;

    @Param("gameId")
    String gameId;

    private int maxVictoryPoints = 0;

    @Inject
    public VictoryPointMainComponent() {

    }

    @OnRender
    public void render() {
        victoryPointsCloseButton.setOnAction(event -> setVisibility(false));

        // render Subcomponent for each victoryPoint
        gamesApi.getGame(gameId).subscribe(response -> {
           if (response.isSuccessful() && response.body() != null) {
               maxVictoryPoints = response.body().gameSettings().victoryPoints();
           }
        }).dispose();

        for (int victoryPoints = 0; victoryPoints <= maxVictoryPoints; victoryPoints++) {
            VictoryPointSubComponent component = app.initAndRender(victoryPointSubComponentProvider.get(),
                    Map.of("victoryPoints", victoryPoints),
                    subscriber);
            victoryPointContainer.getChildren().add(component);
        }

        // TODO update components
        subscriber.subscribe(eventListener.listen("games." + gameId + ".players.updated", PlayerDto.class), event -> {
            // removes player from old victory points
            Optional<Node> result = victoryPointContainer.getChildren().stream().filter(component -> {
                VictoryPointSubComponent pointComponent = (VictoryPointSubComponent) component;
                return pointComponent.hasPlayer(event.data().userId());
            }).findFirst();
            if (result.isPresent()) {
                VictoryPointSubComponent oldComponent = (VictoryPointSubComponent) result.get();
                oldComponent.removePlayer(event.data().userId());
            }

            // adds player to new victory points
            result = victoryPointContainer.getChildren().stream().filter(component -> {
                VictoryPointSubComponent pointComponent = (VictoryPointSubComponent) component;
                return pointComponent.getVictoryPoints() == event.data().victoryPoints();
            }).findFirst();
            if (result.isPresent()) {
                VictoryPointSubComponent oldComponent = (VictoryPointSubComponent) result.get();
                oldComponent.addPlayer(event.data().userId());
            } else {
                throw new RuntimeException("An error has occurred while updating player=" + event.data().userId() + " victory points. " +
                        "No container for victoryPoints=" + event.data().victoryPoints() + " was found!" );
            }
        });
    }

    /**
     * sets the visibility of this component and all subcomponents
     * @param isVisible sets visibility true or false
     */
    public void setVisibility (boolean isVisible) {
        this.setVisible(isVisible);
        this.setManaged(isVisible);
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}
