package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.internal.operators.single.SingleZipArray;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component(view = "Robber.fxml")
public class RobberComponent extends AnchorPane {

    @FXML
    private Button woolP;
    @FXML
    private Button woolM;
    @FXML
    private Button grainP;
    @FXML
    private Button grainM;
    @FXML
    private Button oreP;
    @FXML
    private Button oreM;
    @FXML
    private Button brickP;
    @FXML
    private Button brickM;
    @FXML
    private Button lumberP;
    @FXML
    private Button lumberM;
    @FXML
    private Button confirmButton;

    @Inject
    PioneersApi pioneersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    Subscriber wsSubscriber;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    EventListener eventListener;
    @Inject
    Location location;

    private int woolCount, grainCount, oreCount, brickCount, lumberCount;

    public final ObservableList<PlayerDto> allPlayers = FXCollections.observableArrayList();

    public String action;
    private String gameId;
    private String currentUserId;
    private List<PlayerDto> playersToDropCards;
    private TileDto currentRobberTile;
    private HexSidePair lastClickedLocation;
    private int locX;
    private int locY;
    private int locZ;
    private String targetId;
    private RobberDto currentRobber;
    private PlayerDto currentPlayer;
    private boolean meHasToDropCards;
    private String demoPlayer;
    private List<BuildingDto> buildings = new ArrayList<>();


    @Inject
    public RobberComponent() {
    }


    @OnInit
    public void inint() {
        this.setVisible(false);
    }

    @OnRender
    public void render() {
        woolP.setOnMouseClicked(event -> {
            if (woolCount < 0) {
                woolCount += 1;
            }
        });
        woolM.setOnMouseClicked(event -> {
            woolCount -= 1;
        });
        grainP.setOnMouseClicked(event -> {
            if (grainCount < 0) {
                grainCount += 1;
            }
        });
        grainM.setOnMouseClicked(event -> {
            grainCount -= 1;
        });
        oreP.setOnMouseClicked(event -> {
            if (oreCount < 0) {
                oreCount += 1;
            }
        });
        oreM.setOnMouseClicked(event -> {
            oreCount -= 1;
        });
        brickP.setOnMouseClicked(event -> {
            if (brickCount < 0) {
                brickCount += 1;
            }
        });
        brickM.setOnMouseClicked(event -> {
            brickCount -= 1;
        });
        lumberP.setOnMouseClicked(event -> {
            if (lumberCount < 0) {
                lumberCount += 1;
            }
        });
        lumberM.setOnMouseClicked(event -> {
            lumberCount -= 1;
        });
    }

    public void setLocation(HexSidePair lastClickedLocation) {
        this.lastClickedLocation = lastClickedLocation;
        updateGameState();
    }

    public void updateGameState() {
        this.gameId = tokenStorage.getGameId();
        this.currentUserId = tokenStorage.getUserId();

        subscriber.subscribe(
                pioneersApi.getState(gameId),
                response -> {
                    if (!response.isSuccessful() || response.body().expectedMoves().isEmpty()) {
                        return;
                    }

                    ExpectedMoveDto move = response.body().expectedMoves().getFirst();
                    switch (move.action()) {
                        case "drop":
                            playerHasToDropCards();
                            break;
                        case "rob":
                            placeRobberPhase();
                            break;
                        default:
                    }
                }, Throwable::printStackTrace);
    }

    private void setupDropCardUI() {
        meHasToDropCards = false;

        confirmButton.setOnMouseClicked(event -> {
            ResourceDto dropResources = new ResourceDto(
                    totalDropped(),
                    grainCount, brickCount, oreCount, lumberCount, woolCount
            );
            subscriber.subscribe(pioneersApi.postMove(gameId, "drop", null, null, dropResources, null), response -> {
                if (response.isSuccessful()) {
                    this.setVisible(false);
                    woolCount = 0;
                    grainCount = 0;
                    oreCount = 0;
                    brickCount = 0;
                    lumberCount = 0;
                    updateGameState();
                } else {
                    //in case of a failure broadcast the servers error message
                    String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();

                    Label label = new Label(message);
                    label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                    label.getStyleClass().add("errorMessage");
                }
            }, Throwable::printStackTrace);
        });
    }


    private void playerHasToDropCards() {
        subscriber.subscribe(
                pioneersApi.getPlayers(gameId),
                response -> {
                    if (response.isSuccessful()) {
                        allPlayers.setAll(response.body());
                    }
                }, Throwable::printStackTrace);

        subscriber.subscribe(pioneersApi.getPlayer(gameId, currentUserId), response -> {
            if (response.isSuccessful()) {
                assert response.body() != null;
                int total = totalResources(response.body().resources());
                if (total > 7) {
                    meHasToDropCards = true;
                    this.setVisible(true);
                    setupDropCardUI();
                }
            }
        }, Throwable::printStackTrace);
    }


    private int totalResources(ResourceDto res) {
        return res.brick() + res.lumber() + res.grain() + res.wool() + res.ore();
    }

    private void placeRobberPhase() {
        updateLocation();
        if (lastClickedLocation == null) return;
        System.out.println("place");
        subscriber.subscribe(
                pioneersApi.getPlayers(gameId),
                response -> {
                    if (response.isSuccessful()) {
                        allPlayers.setAll(response.body());
                    }
                }, Throwable::printStackTrace);

        for (PlayerDto player : allPlayers) {
            if (!player.userId().equals(currentUserId)) {
                demoPlayer = player.userId();
            }
        }

        subscriber.subscribe(pioneersApi.getBuildings(gameId), response -> {
            if (response.isSuccessful()) {
                for (BuildingDto building : response.body()) {
                    if (building.owner().equals(demoPlayer)) {
                        buildings.add(building);
                    }
                }
            }
        });

        targetId = demoPlayer;

        RobberDto rob = new RobberDto(locX, locY, locZ, targetId);
        System.out.println(rob);
        subscriber.subscribe(
                pioneersApi.postMove(gameId, "rob", null, rob, null, null),
                response -> {
                    if (response.isSuccessful()) {
                        System.out.println("resp suc");
                        currentRobber = response.body().robber();
                        currentRobberTile = location.getTile();
                        updateGameState();
                    } else {
                        //in case of a failure broadcast the servers error message
                        String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                        JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                        String message = error.get("message").getAsString();

                        Label label = new Label(message);
                        label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                        label.getStyleClass().add("errorMessage");
                        System.out.println(error.get("message").getAsString());
                    }
                }, Throwable::printStackTrace);
    }

    private void updateLocation() {
        if (lastClickedLocation != null) {
            locX = lastClickedLocation.hex().q;
            locY = lastClickedLocation.hex().s;
            locZ = lastClickedLocation.hex().r;
        } else {
            System.out.println("null");
        }
    }

    private int totalDropped() {
        return -1 * (woolCount + grainCount + oreCount + brickCount + lumberCount);
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
        wsSubscriber.dispose();
    }
}