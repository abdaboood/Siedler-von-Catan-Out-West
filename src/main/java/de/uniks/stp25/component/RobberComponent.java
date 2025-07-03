package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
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
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "Robber.fxml")
public class RobberComponent extends StackPane {
    @FXML
    public ImageView oreImage;
    @FXML
    public ImageView woolImage;
    @FXML
    public ImageView grainImage;
    @FXML
    public ImageView brickImage;
    @FXML
    public ImageView lumberImage;
    @FXML
    public StackPane playerCon1;
    @FXML
    public StackPane playerCon2;
    @FXML
    public StackPane playerCon3;
    @FXML
    public StackPane playerCon4;
    @FXML
    public StackPane playerCon5;
    @FXML
    public StackPane playerCon6;
    @FXML
    private StackPane rootPane;
    @FXML
    private AnchorPane dropContainer;
    @FXML
    private AnchorPane robbingContainer;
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
    private ImageView woolP;
    @FXML
    private ImageView woolM;
    @FXML
    private ImageView grainP;
    @FXML
    private ImageView grainM;
    @FXML
    private ImageView oreP;
    @FXML
    private ImageView oreM;
    @FXML
    private ImageView brickP;
    @FXML
    private ImageView brickM;
    @FXML
    private ImageView lumberP;
    @FXML
    private ImageView lumberM;
    @FXML
    private Button confirmButton;

    @FXML
    private ImageView playerAvatar1;
    @FXML
    private ImageView playerAvatar2;
    @FXML
    private ImageView playerAvatar3;
    @FXML
    private ImageView playerAvatar4;
    @FXML
    private ImageView playerAvatar5;
    @FXML
    private ImageView playerAvatar6;

    @FXML
    private Label playerName1;
    @FXML
    private Label playerName2;
    @FXML
    private Label playerName3;
    @FXML
    private Label playerName4;
    @FXML
    private Label playerName5;
    @FXML
    private Label playerName6;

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
    private String selectedTargetId;
    private Image brick;
    private Image lumber;
    private Image grain;
    private Image wool;
    private Image ore;


    @Inject
    public RobberComponent() {
    }

    @OnInit
    public void onInit() {
        this.setVisible(false);
    }

    public interface RobberPopupListener {
        void onPopupClosed();
    }

    private RobberPopupListener popupListener;

    public void setRobberPopupListener(RobberPopupListener listener) {
        this.popupListener = listener;
    }

    public void closePopup() {
        // Hier können Sie die Logik hinzufügen, um das Popup zu schließen
        if (popupListener != null) {
            popupListener.onPopupClosed(); // Benachrichtigen Sie den Listener
        }
        this.setVisible(false); // Setzen Sie die Sichtbarkeit des Räubers auf false
    }

    @OnRender
    public void render() {
        woolMC.setText("0");
        grainMC.setText("0");
        oreMC.setText("0");
        brickMC.setText("0");
        lumberMC.setText("0");
        totalDrops.setText("dropped: 0");

        brick = new Image(BRICK_2D_PATH);
        lumber = new Image(LUMBER_2D_PATH);
        grain = new Image(GRAIN_2D_PATH);
        wool = new Image(WOOL_2D_PATH);
        ore = new Image(ORE_2D_PATH);

        brickImage.setImage(brick);
        lumberImage.setImage(lumber);
        grainImage.setImage(grain);
        woolImage.setImage(wool);
        oreImage.setImage(ore);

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
                    if (move.players().getFirst().equals(tokenStorage.getUserId())) {
                        switch (move.action()) {
                            case "drop":
                                System.out.println("ich wurde aufgerufen1");
                                playerHasToDropCards(); // Überprüfen, ob der Spieler Karten abwerfen muss
                                break;
                            case "rob":
                                placeRobberPhase();
                                break;
                            default:
                                closePopup();
                        }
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
                    closePopup();
                    robbingContainer.setVisible(false);
                    dropContainer.setVisible(false);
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
                    System.out.println("ich wurde aufgerufen2");
                    this.setVisible(true);
                    dropContainer.setVisible(true);
                    robbingContainer.setVisible(false);
                    setupDropCardUI();
                } else {
                    dropContainer.setVisible(false);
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
                    if (!building.owner().equals(currentUserId) && !ownerBuildings.contains(building.owner())) {
                        ownerBuildings.add(building.owner());
                    }
                    continue;
                }

                Integer expectedSide = hexSideMap.get(buildingPos);
                if (expectedSide != null && expectedSide == side) {
                    nearbyBuildings.add(building);
                    if (!building.owner().equals(currentUserId) && !ownerBuildings.contains(building.owner())) {
                        ownerBuildings.add(building.owner());
                    }
                }
            }

            playersIDsCanBeRobbed.setAll(ownerBuildings);
            buildings.setAll(nearbyBuildings);
        });

        if(buildings.isEmpty()){
            selectedTargetId = null;
            robPlayer();
        }

        List<ImageView> avatars = List.of(playerAvatar1, playerAvatar2, playerAvatar3, playerAvatar4, playerAvatar5, playerAvatar6);
        List<Label> names = List.of(playerName1, playerName2, playerName3, playerName4, playerName5, playerName6);

        for (int i = 0; i < avatars.size(); i++) {
            ImageView avatar = avatars.get(i);
            Label name = names.get(i);

            if (i < playersIDsCanBeRobbed.size()) {
                String playerId = playersIDsCanBeRobbed.get(i);

                subscriber.subscribe(usersApi.getUser(tokenStorage.getAccessToken(), playerId), response -> {
                    if (response.isSuccessful() && response.body() != null) {
                        UserDto user = response.body();
                        System.out.println("Am in");
                        Platform.runLater(() -> {
                            name.setText(user.name());
                            avatar.setImage(new Image(user.avatar()));
                            avatar.setVisible(true);
                            name.setVisible(true);

                            avatar.setOnMouseClicked(e -> {
                                // Reset all avatars and names
                                Platform.runLater(() -> {
                                    for (int j = 0; j < avatars.size(); j++) {
                                        avatars.get(j).setImage(null);
                                        names.get(j).setText("");
                                    }
                                });
                                selectedTargetId = playerId;
                                robPlayer();

                            });
                        });
                    }
                }, Throwable::printStackTrace);
            }
        }
    }

    public void robPlayer() {
        this.setVisible(true);
        robbingContainer.setVisible(true);
        dropContainer.setVisible(false);
        RobberDto rob = new RobberDto(locX, locY, locZ, selectedTargetId);

        subscriber.subscribe(
                pioneersApi.postMove(gameId, "rob", null, rob, null, null),
                response -> {
                    if (response.isSuccessful()) {
                        assert response.body() != null;
                        closePopup();
                        robbingContainer.setVisible(false);
                        dropContainer.setVisible(false);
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

    public void setResourcesImages(String style) {
        if (style.equals(InGameImageRepository.TWO_D_STYLE)) {
            brick = new Image(BRICK_2D_PATH);
            lumber = new Image(LUMBER_2D_PATH);
            grain = new Image(GRAIN_2D_PATH);
            wool = new Image(WOOL_2D_PATH);
            ore = new Image(ORE_2D_PATH);

        } else {
            brick = new Image(BRICK_3D_PATH);
            lumber = new Image(LUMBER_3D_PATH);
            grain = new Image(GRAIN_3D_PATH);
            wool = new Image(WOOL_3D_PATH);
            ore = new Image(ORE_3D_PATH);
        }
        brickImage.setImage(brick);
        lumberImage.setImage(lumber);
        grainImage.setImage(grain);
        woolImage.setImage(wool);
        oreImage.setImage(ore);

    }


    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
        wsSubscriber.dispose();
    }
}