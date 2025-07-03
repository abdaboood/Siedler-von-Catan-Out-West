package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.*;

@Component(view = "Robber.fxml")
public class RobberComponent extends StackPane {
    @FXML
    private StackPane rootPane;
    @FXML
    private AnchorPane dropContainer;
    @FXML
    private HBox robbingContainer;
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
    @Inject
    UsersApi usersApi;

    private int woolCount, grainCount, oreCount, brickCount, lumberCount;

    public final ObservableList<PlayerDto> allPlayers = FXCollections.observableArrayList();
    public final ObservableList<UserDto> playersCanBeRobbed = FXCollections.observableArrayList();
    public final ObservableList<String> playersIDsCanBeRobbed = FXCollections.observableArrayList();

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
                            this.setVisible(false);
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
                    dropContainer.setVisible(true);
                    robbingContainer.setVisible(false);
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
            List<String> ownerBuildings = new ArrayList<>();

            Map<List<Integer>, Integer> hexSideMap = Map.of(
                    List.of(locX, locY + 1, locZ - 1), 6, // left side 6
                    List.of(locX - 1, locY, locZ + 1), 0, // left side 0
                    List.of(locX + 1, locY, locZ - 1), 6, // right side 6
                    List.of(locX, locY - 1, locZ + 1), 0  // right side 0
            );

            for (BuildingDto building : buildingResponse.body()) {
                if (!building.type().equals("settlement") && !building.type().equals("city")) continue;

                int bx = (int) building.x();
                int by = (int) building.y();
                int bz = (int) building.z();
                int side = (int) building.side();

                List<Integer> buildingPos = List.of(bx, by, bz);

                if (buildingPos.equals(List.of(locX, locY, locZ))) {
                    nearbyBuildings.add(building);
                    ownerBuildings.add(building.owner());
                    continue;
                }

                Integer expectedSide = hexSideMap.get(buildingPos);
                if (expectedSide != null && expectedSide == side) {
                    nearbyBuildings.add(building);
                    ownerBuildings.add(building.owner());
                }
            }

            playersIDsCanBeRobbed.setAll(ownerBuildings);
            buildings.setAll(nearbyBuildings);
            System.out.println("playersIDsCanBeRobbed = " + playersIDsCanBeRobbed);
            System.out.println("buildings = " + buildings);
        });

        Map<String, ImageView> avatarMap = new HashMap<>();

        int count = 1;
        for (String ownerId : playersIDsCanBeRobbed) {
            System.out.println("ownerId = " + ownerId);
            int finalCount = count;
            subscriber.subscribe(usersApi.getUser(tokenStorage.getAccessToken(), ownerId), response -> {
                if (response.isSuccessful()) {
                    UserDto player = response.body();
                    assert response.body() != null;
                    StackPane playerContainer = new StackPane();
                    VBox vBox = new VBox();
                    ImageView playerAvatar = new ImageView(new Image(player.avatar()));
                    String id = "player" + finalCount;
                    playerAvatar.setId(id);
                    avatarMap.put(id, playerAvatar);

                    Label playerName = new Label(player.name());
                    vBox.alignmentProperty().setValue(Pos.CENTER);
                    vBox.getChildren().addAll(playerName, playerAvatar);
                    playerContainer.getChildren().add(vBox);
                    setAlignment(playerAvatar, Pos.CENTER);

                    System.out.println("playername = " + player.name());
                    System.out.println("playeravatar = " + player.avatar());

                    robbingContainer.getChildren().add(playerContainer);

                }
            });
            count++;
        }

        System.out.println("playersCanBeRobbed = " + playersCanBeRobbed);


        System.out.println("here 1");

        this.setVisible(true);
        location.setVisible(true);
        robbingContainer.setVisible(true);
        dropContainer.setVisible(false);

        for (Map.Entry<String, ImageView> entry : avatarMap.entrySet()) {
            System.out.println("here 2");
            entry.getValue().setOnMouseClicked(event -> {
                System.out.println(entry.getKey() + " wurde geklickt!");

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
            });
        }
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