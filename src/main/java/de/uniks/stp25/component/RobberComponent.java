package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.controlsfx.control.PopOver;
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
public class RobberComponent extends StackPane {


    @FXML
    public Label lumberMC;
    @FXML
    public Label oreMC;
    @FXML
    public Label brickMC;
    @FXML
    public Label grainMC;
    @FXML
    public Label woolMC;
    @FXML
    public Label totalDrops;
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
    private RobberDto currentRobber;
    private String demoPlayer;
    private final ObservableList<BuildingDto> buildings = FXCollections.observableArrayList();
    private ResourceDto playerResources;
    private int hasToDrop;
    private boolean dropNumber;


    @Inject
    public RobberComponent() {
    }

    @OnInit
    public void onInit() {
        this.setVisible(false);
    }

    @OnRender
    public void render() {
        woolMC.setText("0");
        grainMC.setText("0");
        oreMC.setText("0");
        brickMC.setText("0");
        lumberMC.setText("0");
        totalDrops.setText("dropped: 0");

        woolP.setOnMouseClicked(event -> {
            if (woolCount < 0) {
                woolCount += 1;
                woolMC.setText(String.valueOf(woolCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });
        grainP.setOnMouseClicked(event -> {
            if (grainCount < 0) {
                grainCount += 1;
                grainMC.setText(String.valueOf(grainCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });
        oreP.setOnMouseClicked(event -> {
            if (oreCount < 0) {
                oreCount += 1;
                oreMC.setText(String.valueOf(oreCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });
        brickP.setOnMouseClicked(event -> {
            if (brickCount < 0) {
                brickCount += 1;
                brickMC.setText(String.valueOf(brickCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });
        lumberP.setOnMouseClicked(event -> {
            if (lumberCount < 0) {
                lumberCount += 1;
                lumberMC.setText(String.valueOf(lumberCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });
        woolM.setOnMouseClicked(event -> {
            if (woolCount > -playerResources.wool()) {
                woolCount -= 1;
                woolMC.setText(String.valueOf(woolCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });

        grainM.setOnMouseClicked(event -> {
            if (grainCount > -playerResources.grain()) {
                grainCount -= 1;
                grainMC.setText(String.valueOf(grainCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });

        oreM.setOnMouseClicked(event -> {
            if (oreCount > -playerResources.ore()) {
                oreCount -= 1;
                oreMC.setText(String.valueOf(oreCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });

        lumberM.setOnMouseClicked(event -> {
            if (lumberCount > -playerResources.lumber()) {
                lumberCount -= 1;
                lumberMC.setText(String.valueOf(lumberCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
        });

        brickM.setOnMouseClicked(event -> {
            if (brickCount > -playerResources.brick()) {
                brickCount -= 1;
                brickMC.setText(String.valueOf(brickCount));
                totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
            }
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
                    if (!response.isSuccessful() || Objects.requireNonNull(response.body()).expectedMoves().isEmpty()) {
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
                    woolMC.setText("0");
                    grainMC.setText("0");
                    oreMC.setText("0");
                    brickMC.setText("0");
                    lumberMC.setText("0");
                    dropNumber = false;
                    updateGameState();
                } else {
                    //in case of a failure broadcast the servers an error message
                    String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    Label label = new Label(message);
                    label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                    label.getStyleClass().add("errorMessage");
                    PopOver popOver = new PopOver(label);
                    popOver.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    Platform.runLater(() -> popOver.show(totalDrops));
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
                playerResources = response.body().resources();
                int total = totalResources(response.body().resources());
                if (total > 7) {
                    if (!dropNumber) {
                        totalDrops.setText("dropped: " + hasToDrop + " / " + totalDropped());
                        dropNumber = true;
                    }
                    this.setVisible(true);
                    setupDropCardUI();
                }
            }
        }, Throwable::printStackTrace);
    }


    private int totalResources(ResourceDto res) {
        int i = res.brick() + res.lumber() + res.grain() + res.wool() + res.ore();
        hasToDrop = i / 2;
        return i;
    }

    private void placeRobberPhase() {
        updateLocation();
        if (lastClickedLocation == null) return;
        subscriber.subscribe(
                pioneersApi.getPlayers(gameId),
                response -> {
                    if (response.isSuccessful()) {
                        allPlayers.setAll(response.body());
                    }
                }, Throwable::printStackTrace);

        subscriber.subscribe(pioneersApi.getBuildings(gameId), buildingResponse -> {
            if (!buildingResponse.isSuccessful() || buildingResponse.body() == null) return;

            List<BuildingDto> nearbyBuildings = new ArrayList<>();

            // Definiere angrenzende Positionen am Vertex (Hex-Vertex-Nachbarn)
            List<int[]> adjacentHexes = List.of(
                    new int[]{locX, locY + 1, locZ - 1},
                    new int[]{locX - 1, locY, locZ + 1},
                    new int[]{locX + 1, locY, locZ - 1},
                    new int[]{locX, locY - 1, locZ + 1}
            );

            int[] forLeftSide6 = new int[]{locX, locY + 1, locZ - 1};
            int[] forLeftSide0 = new int[]{locX - 1, locY, locZ + 1};
            int[] forRightSide6 = new int[]{locX + 1, locY, locZ - 1};
            int[] forRightSide0 = new int[]{locX, locY - 1, locZ + 1};

            for (BuildingDto building : buildingResponse.body()) {
                if (building.type().equals("settlement") || building.type().equals("city")) {

                    int bx = (int) building.x();
                    int by = (int) building.y();
                    int bz = (int) building.z();

                    // Direkter Treffer
                    if (bx == locX && by == locY && bz == locZ) {
                        nearbyBuildings.add(building);
                    } else {

                        for (int[] hex : adjacentHexes) {
                            if (bx == hex[0] && by == hex[1] && bz == hex[2]) {
                                if (hex[0] == forLeftSide0[0] && hex[1] == forLeftSide0[1] && hex[2] == forLeftSide0[2] && building.side() == 0) {
                                    nearbyBuildings.add(building);
                                    System.out.println("left0");
                                } else if (hex[0] == forRightSide0[0] && hex[1] == forRightSide0[1] && hex[2] == forRightSide0[2] && building.side() == 0) {
                                    nearbyBuildings.add(building);
                                    System.out.println("right0");
                                } else if (hex[0] == forLeftSide6[0] && hex[1] == forLeftSide6[1] && hex[2] == forLeftSide6[2] && building.side() == 6) {
                                    System.out.println("left6");
                                    nearbyBuildings.add(building);
                                } else if (hex[0] == forRightSide6[0] && hex[1] == forRightSide6[1] && hex[2] == forRightSide6[2] && building.side() == 6) {
                                    nearbyBuildings.add(building);
                                    System.out.println("right6");
                                }
                            }
                        }
                    }
                }
            }

            buildings.setAll(nearbyBuildings);
            System.out.println("Gebäude um Tile " + buildings);
        });

        String targetId = null;

        RobberDto rob = new RobberDto(locX, locY, locZ, targetId);


        subscriber.subscribe(
                pioneersApi.postMove(gameId, "rob", null, rob, null, null),
                response -> {
                    if (response.isSuccessful()) {
                        assert response.body() != null;
                        currentRobber = response.body().robber();
                        currentRobberTile = location.getTile();
                        updateGameState();
                    } else {
                        //in case of a failure broadcast the servers an error message
                        String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                        JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                        String message = error.get("message").getAsString();

                        Label label = new Label(message);
                        label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                        label.getStyleClass().add("errorMessage");
                    }
                }, Throwable::printStackTrace);
    }

    private void updateLocation() {
        if (lastClickedLocation != null) {
            locX = lastClickedLocation.hex().q;
            locY = lastClickedLocation.hex().s;
            locZ = lastClickedLocation.hex().r;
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