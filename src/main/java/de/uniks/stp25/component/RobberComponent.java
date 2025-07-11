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
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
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
    public AnchorPane dropContainer;
    @FXML
    public AnchorPane robbingContainer;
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
    public ImageView woolP;
    @FXML
    private ImageView woolM;
    @FXML
    public ImageView grainP;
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
    public ImageView lumberP;
    @FXML
    private ImageView lumberM;
    @FXML
    public ImageView confirmButton;
    @FXML
    public ImageView robImage;
    @FXML
    private ImageView playerAvatar1;
    @FXML
    private ImageView playerAvatar2;
    @FXML
    private ImageView playerAvatar3;


    @FXML
    private Label playerName1;
    @FXML
    private Label playerName2;
    @FXML
    private Label playerName3;

    @FXML
    public Label lumberC;
    @FXML
    public Label brickC;
    @FXML
    public Label grainC;
    @FXML
    public Label woolC;
    @FXML
    public Label oreC;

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

    public int woolCount;
    public int grainCount;
    public int oreCount;
    public int brickCount;
    public int lumberCount;

    public final ObservableList<PlayerDto> allPlayers = FXCollections.observableArrayList();
    public final ObservableList<String> playersIDsCanBeRobbed = FXCollections.observableArrayList();

    public String gameId;
    private String currentUserId;
    public HexSidePair lastClickedLocation;
    public int locX;
    public int locY;
    public int locZ;
    private final ObservableList<BuildingDto> buildings = FXCollections.observableArrayList();
    public ResourceDto playerResources;
    public int hasToDrop;
    public String selectedTargetId;
    private Image brick;
    private Image lumber;
    private Image grain;
    private Image wool;
    private Image ore;
    public int totalRes;

    public List<ImageView> avatars;
    public List<Label> names;

    private static final boolean IS_TEST_MODE = Boolean.getBoolean("test.mode");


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
        if (popupListener != null) {
            popupListener.onPopupClosed();
        }
        this.setVisible(false);
    }

    @OnRender
    public void render() {
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.BLACK);
        confirmButton.setEffect(shadow);

        names = List.of(playerName1, playerName2, playerName3);
        avatars = List.of(playerAvatar1, playerAvatar2, playerAvatar3);
        woolMC.setText("0");
        grainMC.setText("0");
        oreMC.setText("0");
        brickMC.setText("0");
        lumberMC.setText("0");

        playerName1.setVisible(false);
        playerAvatar1.setVisible(false);
        playerName2.setVisible(false);
        playerAvatar2.setVisible(false);
        playerName3.setVisible(false);
        playerAvatar3.setVisible(false);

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
            }
        });
        grainP.setOnMouseClicked(event -> {
            if (grainCount < 0) {
                grainCount += 1;
                grainMC.setText(String.valueOf(grainCount));
                updateResourceLabels();
            }
        });
        oreP.setOnMouseClicked(event -> {
            if (oreCount < 0) {
                oreCount += 1;
                oreMC.setText(String.valueOf(oreCount));
                updateResourceLabels();
            }
        });
        brickP.setOnMouseClicked(event -> {
            if (brickCount < 0) {
                brickCount += 1;
                brickMC.setText(String.valueOf(brickCount));
                updateResourceLabels();
            }
        });
        lumberP.setOnMouseClicked(event -> {
            if (lumberCount < 0) {
                lumberCount += 1;
                lumberMC.setText(String.valueOf(lumberCount));
                updateResourceLabels();
            }
        });
        woolM.setOnMouseClicked(event -> {
            if (woolCount > -playerResources.wool() && totalDropped() < hasToDrop) {
                woolCount -= 1;
                woolMC.setText(String.valueOf(woolCount));
                updateResourceLabels();
            }
        });

        grainM.setOnMouseClicked(event -> {
            if (grainCount > -playerResources.grain() && totalDropped() < hasToDrop) {
                grainCount -= 1;
                grainMC.setText(String.valueOf(grainCount));
                updateResourceLabels();
            }
        });

        oreM.setOnMouseClicked(event -> {
            if (oreCount > -playerResources.ore() && totalDropped() < hasToDrop) {
                oreCount -= 1;
                oreMC.setText(String.valueOf(oreCount));
                updateResourceLabels();
            }
        });

        lumberM.setOnMouseClicked(event -> {
            if (lumberCount > -playerResources.lumber() && totalDropped() < hasToDrop) {
                lumberCount -= 1;
                lumberMC.setText(String.valueOf(lumberCount));
                updateResourceLabels();
            }
        });

        brickM.setOnMouseClicked(event -> {
            if (brickCount > -playerResources.brick() && totalDropped() < hasToDrop) {
                brickCount -= 1;
                brickMC.setText(String.valueOf(brickCount));
                updateResourceLabels();
            }
        });

        playerAvatar1.setOnMouseClicked(event -> {
            playerAvatar1.setVisible(false);
            playerAvatar1.setImage(null);
            playerName1.setVisible(false);
            playerName1.setText("");
            selectedTargetId = playersIDsCanBeRobbed.getFirst();
            robPlayer();
        });
        playerAvatar2.setOnMouseClicked(event -> {
            playerAvatar2.setVisible(false);
            playerAvatar2.setImage(null);
            playerName2.setVisible(false);
            playerName2.setText("");
            selectedTargetId = playersIDsCanBeRobbed.get(1);
            robPlayer();
        });
        playerAvatar3.setOnMouseClicked(event -> {
            playerAvatar3.setVisible(false);
            playerAvatar3.setImage(null);
            playerName3.setVisible(false);
            playerName3.setText("");
            selectedTargetId = playersIDsCanBeRobbed.get(2);
            robPlayer();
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
                                playerHasToDropCards();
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

    public void setupDropCardUI() {
        totalDrops.setText("You have " + totalRes + " cards. Discard " + hasToDrop + " cards");
        confirmButton.setOnMouseClicked(event -> {
            ResourceCountDto dropResources = new ResourceCountDto(
                    grainCount, brickCount, oreCount, lumberCount, woolCount
            );
            subscriber.subscribe(pioneersApi.postMove(gameId, "drop", null, null, dropResources, null), response -> {
                if (response.isSuccessful()) {
                    closePopup();
                    allPlayers.clear();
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


    public void playerHasToDropCards() {
        subscriber.subscribe(
                pioneersApi.getPlayers(gameId),
                response -> {
                    if (response.isSuccessful()) {
                        allPlayers.setAll(response.body());
                    }
                }, Throwable::printStackTrace);
        subscriber.subscribe(pioneersApi.getPlayer(gameId, currentUserId), response -> {
            if (response.isSuccessful()) {
                playerResources = Objects.requireNonNull(response.body()).resources();
                int total = totalResources(response.body().resources());
                if (total > 7) {
                    this.setVisible(true);
                    setResources();
                    dropContainer.setVisible(true);
                    robbingContainer.setVisible(false);
                    setupDropCardUI();
                } else {
                    dropContainer.setVisible(false);
                }
            }
        }, Throwable::printStackTrace);
    }


    public int totalResources(ResourceDto res) {
        int i = res.brick() + res.lumber() + res.grain() + res.wool() + res.ore();
        totalRes = i;
        hasToDrop = i / 2;
        return i;
    }

    public void placeRobberPhase() {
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

        if (playersIDsCanBeRobbed.isEmpty()) {
            selectedTargetId = null;
            robPlayer();
        } else if (playersIDsCanBeRobbed.size() == 1) {
            selectedTargetId = playersIDsCanBeRobbed.getFirst();
            robPlayer();
        } else {
            this.setVisible(true);
            robbingContainer.setVisible(true);
            dropContainer.setVisible(false);
            for (int i = 0; i < 3; i++) {
                if (i < playersIDsCanBeRobbed.size()) {
                    String playerId = playersIDsCanBeRobbed.get(i);

                    int index = i;
                    subscriber.subscribe(usersApi.getUser(tokenStorage.getAccessToken(), playerId), response -> {
                        if (response.isSuccessful() && response.body() != null) {
                            UserDto user = response.body();
                            Platform.runLater(() -> {
                                names.get(index).setText(user.name());
                                try {
                                    avatars.get(index).setImage(new Image(user.avatar()));
                                } catch (Exception e) {
                                    avatars.get(index).setImage(new Image(QUESTION_PATH));
                                }
                                avatars.get(index).setVisible(true);
                                names.get(index).setVisible(true);
                            });
                        }
                    }, Throwable::printStackTrace);
                }
            }
        }
    }

    public void robPlayer() {
        RobberDto rob = new RobberDto(locX, locY, locZ, selectedTargetId);

        subscriber.subscribe(
                pioneersApi.postMove(gameId, "rob", null, rob, null, null),
                response -> {
                    if (response.isSuccessful()) {
                        closePopup();
                        allPlayers.clear();
                        buildings.clear();
                        playersIDsCanBeRobbed.clear();
                        playerAvatar1.setVisible(false);
                        playerAvatar2.setVisible(false);
                        playerAvatar3.setVisible(false);
                        playerName1.setVisible(false);
                        playerName2.setVisible(false);
                        playerName3.setVisible(false);
                        playerAvatar1.setImage(null);
                        playerAvatar2.setImage(null);
                        playerAvatar3.setImage(null);
                        playerName1.setText("");
                        playerName2.setText("");
                        playerName3.setText("");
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

    public void updateLocation() {
        if (lastClickedLocation != null) {
            locX = lastClickedLocation.hex().q;
            locY = lastClickedLocation.hex().s;
            locZ = lastClickedLocation.hex().r;
        }
    }

    private int totalDropped() {
        return -1 * (woolCount + grainCount + oreCount + brickCount + lumberCount);
    }

    public void setResources() {
        lumberC.setText(String.valueOf(playerResources.lumber()));
        brickC.setText(String.valueOf(playerResources.brick()));
        grainC.setText(String.valueOf(playerResources.grain()));
        woolC.setText(String.valueOf(playerResources.wool()));
        oreC.setText(String.valueOf(playerResources.ore()));
    }

    private void updateResourceLabels() {
        woolC.setText(String.valueOf(playerResources.wool() + woolCount));
        grainC.setText(String.valueOf(playerResources.grain() + grainCount));
        oreC.setText(String.valueOf(playerResources.ore() + oreCount));
        brickC.setText(String.valueOf(playerResources.brick() + brickCount));
        lumberC.setText(String.valueOf(playerResources.lumber() + lumberCount));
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
        try {
            if (subscriber != null) {
                subscriber.dispose();
                subscriber = null;
            }

            if (wsSubscriber != null) {
                wsSubscriber.dispose();
                wsSubscriber = null;
            }
        } catch (Exception e) {
            System.err.println("Error during cleanup: " + e.getMessage());
            e.printStackTrace();
        }

        allPlayers.clear();
        playersIDsCanBeRobbed.clear();
        playerResources = null;
        selectedTargetId = null;
        lastClickedLocation = null;
    }
}