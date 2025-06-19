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
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnInit;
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

    String action;

    HexSidePair lastClickedLocation;

    int locX;
    int locY;
    int locZ;
    int locSide;

    ExpectedMoveDto currentMove;
    MoveDto currentBuilding;

    @Inject
    public BuildingComponent() {
    }

    @OnRender
    public void onRender() {
        barColor.setOnMouseClicked(event -> {
            tokenStorage.setBuildingType("settlement");
        });
        bankColor.setOnMouseClicked(event -> {
            tokenStorage.setBuildingType("city");
        });
        trackColor.setOnMouseClicked(event -> {
            tokenStorage.setBuildingType("road");
        });
    }

    private void updateLocation() {
        if (lastClickedLocation != null) {
            locX = lastClickedLocation.hex().q;
            locY = lastClickedLocation.hex().r;
            locZ = lastClickedLocation.hex().s;
            locSide = lastClickedLocation.side();
        }
    }

    public void setup(HexSidePair lastClickedLocation){
        this.lastClickedLocation = lastClickedLocation;
        setItem(this.gameId);
    }

    @Override
    public void setItem(@NotNull String gameId) {
        this.gameId = tokenStorage.getGameId();
        updateLocation();
        updateState();

        subscriber.subscribe(pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()), response -> {
            if (response.isSuccessful()) {
                currentPlayer = Objects.requireNonNull(response.body()).userId();
                bankColor.setStyle("-fx-background-color: " + response.body().color());
                barColor.setStyle("-fx-background-color: " + response.body().color());
                trackColor.setStyle("-fx-background-color: " + response.body().color());
            }
        }, Throwable::printStackTrace);

        CreateBuildingDto createBuildingDto = new CreateBuildingDto(locX, locY, locZ, locSide, tokenStorage.getBuildingType());

        switch (currentMove == null ? "" : currentMove.action()) {
            case "founding-settlement-1":
                setCurrentMoveId(gameId, "founding-settlement-1", createBuildingDto);
                break;
            case "founding-settlement-2":
                setCurrentMoveId(gameId, "founding-settlement-2", createBuildingDto);
                break;
            case "founding-road-1":
                setCurrentMoveId(gameId, "founding-road-1", createBuildingDto);
                break;
            case "founding-road-2":
                setCurrentMoveId(gameId, "founding-road-2", createBuildingDto);
                break;
            case "build":
                setCurrentMoveId(gameId, "build", createBuildingDto);
            default:
        }
    }

    private void setCurrentMoveId(@NotNull String gameId, String action, CreateBuildingDto createBuildingDto) {
        subscriber.subscribe(pioneersApi.postMove(tokenStorage.getGameId(), action, createBuildingDto), response -> {
            if (response.isSuccessful()) {
                System.out.println("asdas: " + lastClickedLocation);
                System.out.println("BuildingComponent: setCurrentMoveId: " + createBuildingDto.x() + ", " + createBuildingDto.y() + ", " + createBuildingDto.z() + ", " + createBuildingDto.side() + ", " + createBuildingDto.type());
                currentBuilding = Objects.requireNonNull(response.body());
                currentMoveId = currentBuilding._id();
                tokenStorage.setErrorMessage(new Label(""));
            } else {
                //in case of a failure broadcast the servers error message
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

                System.out.println(message);

                Label label = new Label(message);
                label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                label.getStyleClass().add("errorMessage");
                tokenStorage.setErrorMessage(label);
            }
        }, Throwable::printStackTrace);
    }


    //get the current move and the player in turn
    private void updateState() {
        subscriber.subscribe(pioneersApi.getState(this.gameId), response -> {
            if (response.isSuccessful()) {
                //if action is founding-roll the first player on the players list in expectedMove is the player in turn
                //if action is roll then the players list in expectedMove only contains one player who is in turn
                this.currentMove = Objects.requireNonNull(response.body()).expectedMoves().getFirst();
                this.currentPlayer = currentMove.players().getFirst();
            }
        }, Throwable::printStackTrace);
    }
}
