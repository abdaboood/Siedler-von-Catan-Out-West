package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.CreateBuildingDto;
import de.uniks.stp25.api.dto.ExpectedMoveDto;
import de.uniks.stp25.api.dto.MoveDto;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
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

    int locX;
    int locY;
    int locZ;
    int locSide;

    ExpectedMoveDto currentMove;
    MoveDto currentBuilding;

    @Inject
    GameBoardComponent gameBoardComponent;

    @Inject
    BuildingComponent() {
    }

    @OnRender
    public void onRender() {
        barColor.setOnMouseClicked(event -> {
            currentBuildingType = "settlement";
            setItem(this.gameId);

        });
        bankColor.setOnMouseClicked(event -> {
            currentBuildingType = "city";
            setItem(this.gameId);
        });
        trackColor.setOnMouseClicked(event -> {
            currentBuildingType = "road";
            setItem(this.gameId);
        });

        HexSidePair lastClickLocation = gameBoardComponent.getLastClickedLocation();

        if (lastClickLocation == null) {
            lastClickLocation = new HexSidePair(new Hex(0, 0, 0), 0);
        }

        locX = lastClickLocation.hex().q;
        locY = lastClickLocation.hex().r;
        locZ = lastClickLocation.hex().s;
        locSide = lastClickLocation.side();

    }

    @Override
    public void setItem(@NotNull String gameId) {
        this.gameId = gameId;

        subscriber.subscribe(pioneersApi.getPlayer(gameId, tokenStorage.getUserId()), response -> {
            if (response.isSuccessful()) {
                currentPlayer = Objects.requireNonNull(response.body()).userId();
                bankColor.setStyle("-fx-background-color: " + response.body().color());
                barColor.setStyle("-fx-background-color: " + response.body().color());
                trackColor.setStyle("-fx-background-color: " + response.body().color());
            }
        }, Throwable::printStackTrace);

        CreateBuildingDto createBuildingDto = new CreateBuildingDto(locX, locY, locZ, locSide, currentBuildingType);

        subscriber.subscribe(pioneersApi.postMove(gameId, "founding-settlement-1", createBuildingDto), response -> {
            if (response.isSuccessful()) {
                currentBuilding = Objects.requireNonNull(response.body());
                currentMoveId = currentBuilding._id();
            } else {
                //in case of a failure broadcast the servers error message
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

                Label label = new Label(message);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Join Game Failed");
                Platform.runLater(() -> pop.show(bankColor));
            }
        }, Throwable::printStackTrace);

        subscriber.subscribe(pioneersApi.postMove(gameId, "founding-settlement-2", createBuildingDto), response -> {
            ;
            if (response.isSuccessful()) {
                ;
                currentBuilding = Objects.requireNonNull(response.body());
                currentMoveId = currentBuilding._id();
            } else {
                //in case of a failure broadcast the servers error message
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

                Label label = new Label(message);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Join Game Failed");
                Platform.runLater(() -> pop.show(bankColor));
            }
        }, Throwable::printStackTrace);

        subscriber.subscribe(pioneersApi.postMove(gameId, "founding-road-1", createBuildingDto), response -> {
            if (response.isSuccessful()) {
                currentBuilding = Objects.requireNonNull(response.body());
                currentMoveId = currentBuilding._id();
            } else {
                //in case of a failure broadcast the servers error message
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

                Label label = new Label(message);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Join Game Failed");
                Platform.runLater(() -> pop.show(bankColor));
            }
        }, Throwable::printStackTrace);

        subscriber.subscribe(pioneersApi.postMove(gameId, "founding-road-2", createBuildingDto), response -> {
            if (response.isSuccessful()) {
                currentBuilding = Objects.requireNonNull(response.body());
                currentMoveId = currentBuilding._id();
            } else {
                //in case of a failure broadcast the servers error message
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

                Label label = new Label(message);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Join Game Failed");
                Platform.runLater(() -> pop.show(bankColor));
            }
        }, Throwable::printStackTrace);

        subscriber.subscribe(pioneersApi.postMove(gameId, "build", createBuildingDto), response -> {
            if (response.isSuccessful()) {
                currentBuilding = Objects.requireNonNull(response.body());
                currentMoveId = currentBuilding._id();
            } else {
                //in case of a failure broadcast the servers error message
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

                Label label = new Label(message);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.setTitle("Join Game Failed");
                Platform.runLater(() -> pop.show(bankColor));
            }
        }, Throwable::printStackTrace);
    }
}
