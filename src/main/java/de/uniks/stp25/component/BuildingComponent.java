package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.ExpectedMoveDto;
import de.uniks.stp25.api.dto.MoveDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.Objects;

@Component(view = "Building.fxml")
public class BuildingComponent extends VBox implements ReusableItemComponent<String> {
    @FXML
    public AnchorPane anchor;
    @FXML
    public VBox bankColor;
    @FXML
    public VBox barColor;
    @FXML
    public VBox trackColor;
    @FXML
    public Label bankLeftLabel;
    @FXML
    public Label barLeftLabel;
    @FXML
    public Label trackLeftLabel;


    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    EventListener eventListener;

    public VBox root = this;
    String gameId;
    String currentPlayer;
    String currentMoveId;
    String currentBuildingId;
    String currentBuildingType;
    String currentBuildingColor;
    String currentBuildingName;
    String currentBuildingLeft;

    ExpectedMoveDto currentMove;


    @Inject
    BuildingComponent() {
    }

    @OnRender
    public void onRender() {

    }


    @Override
    public void setItem(@NotNull String gameId) {
        this.gameId = gameId;

        //connect webSocket
        //when a new move is created with actiontype of founding-roll or roll than start the animation with the correct
        //dice images
        subscriber.subscribe(eventListener.listen("games." + this.gameId + ".moves.*.created", MoveDto.class), event -> {
            if (!event.data().userId().equals(tokenStorage.getUserId())
                    && (event.data().action().equals("founding-roll") | event.data().action().equals("roll"))) {
                updateState();
            }

        });

        subscriber.subscribe(pioneersApi.getPlayer(gameId, ), response -> {
            if (response.isSuccessful()) {
                currentPlayer = Objects.requireNonNull(response.body()).userId();
                bankColor.setStyle("-fx-background-color: " + response.body().color());
                barColor.setStyle("-fx-background-color: " + response.body().color());
                trackColor.setStyle("-fx-background-color: " + response.body().color());

                updateState();
            }
        }, Throwable::printStackTrace);




        updateState();
    }

    //get the current move and the player in turn
    private void updateState() {
        subscriber.subscribe(pioneersApi.getState(this.gameId), response -> {
            if (response.isSuccessful()) {
                //if action is founding-roll the first player on the player list in expectedMove is the player in turn
                //if action is roll, then the players list in expectedMove only contains one player who is in turn
                this.currentMove = Objects.requireNonNull(response.body()).expectedMoves().getFirst();
                this.currentPlayer = currentMove.players().getFirst();

                if (tokenStorage.getUserId().equals(this.currentPlayer) && (currentMove.action().equals("founding-roll") | currentMove.action().equals("roll"))) {
                } else {
                }
            }
        }, Throwable::printStackTrace);
    }
}
