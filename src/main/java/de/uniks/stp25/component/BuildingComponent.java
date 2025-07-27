package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.CreateBuildingDto;
import de.uniks.stp25.api.dto.ExpectedMoveDto;
import de.uniks.stp25.api.dto.MoveDto;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.GameBoardService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.BUILD_PLACE;
import static de.uniks.stp25.util.Constants.*;
import static de.uniks.stp25.util.InGameImageRepository.*;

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
    @FXML
    public ImageView grain;
    @FXML
    public ImageView grain1;
    @FXML
    public ImageView grain2;
    @FXML
    public ImageView lumber;
    @FXML
    public ImageView lumber1;
    @FXML
    public ImageView ore;
    @FXML
    public ImageView ore1;
    @FXML
    public ImageView ore2;
    @FXML
    public ImageView brick;
    @FXML
    public ImageView brick2;
    @FXML
    public ImageView wool;
    @FXML
    public ImageView bank;
    @FXML
    public ImageView bar;
    @FXML
    public ImageView track;
    public VBox root = this;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    GameBoardService gameBoardService;
    @Inject
    Subscriber subscriber;
    @Inject
    Subscriber subscriber2;
    @Inject
    Subscriber subscriber3;
    @Inject
    EventListener eventListener;
    @Inject
    SoundService soundService;
    @Inject
    InGameImageRepository inGameImageRepository;

    String gameId;
    String currentPlayer;
    String currentMoveId;

    Glow glow = new Glow();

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

    @OnInit
    public void init() {
        subscriber3.subscribe(pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()),
                response -> {
                    if (response.isSuccessful() && response.body() != null) {
                        bankLeftLabel.setText(String.valueOf(response.body().remainingBuildings().city()));
                        barLeftLabel.setText(String.valueOf(response.body().remainingBuildings().settlement()));
                        trackLeftLabel.setText(String.valueOf(response.body().remainingBuildings().road()));
                    }
                }, Throwable::printStackTrace);


        subscriber2.subscribe(eventListener.listen("games." + tokenStorage.getGameId() + ".players.*.updated", PlayerDto.class), event -> {
            bankLeftLabel.setText(String.valueOf(event.data().remainingBuildings().city()));
            barLeftLabel.setText(String.valueOf(event.data().remainingBuildings().settlement()));
            trackLeftLabel.setText(String.valueOf(event.data().remainingBuildings().road()));
        });
    }

    @OnRender
    public void onRender() {
        glow.setLevel(1);

        barColor.setOnMouseClicked(event -> {
            tokenStorage.setBuildingType("settlement");
            barColor.setEffect(glow);
            bankColor.setEffect(null);
            trackColor.setEffect(null);
        });
        bankColor.setOnMouseClicked(event -> {
            tokenStorage.setBuildingType("city");
            barColor.setEffect(null);
            bankColor.setEffect(glow);
            trackColor.setEffect(null);
        });
        trackColor.setOnMouseClicked(event -> {
            tokenStorage.setBuildingType("road");
            barColor.setEffect(null);
            bankColor.setEffect(null);
            trackColor.setEffect(glow);
        });
    }

    private void updateLocation() {
        if (lastClickedLocation != null) {
            locX = lastClickedLocation.hex().q;
            locY = lastClickedLocation.hex().s;
            locZ = lastClickedLocation.hex().r;
            locSide = lastClickedLocation.side();

            int normalizedRadius = (Math.abs(locX) + Math.abs(locY) + Math.abs(locZ)) / 2;

            if (Objects.nonNull(tokenStorage.getBuildingType())) {
                if (tokenStorage.getBuildingType().equals("settlement") || tokenStorage.getBuildingType().equals("city")) {
                    if (gameBoardService.getMapRadius() < normalizedRadius) {
                        if (locSide == 0) {
                            locSide = 6;
                        } else {
                            locSide = 0;
                        }
                    }
                }
            }


        }
    }

    public void setup(HexSidePair lastClickedLocation) {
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
            case "build-road":
                setCurrentMoveId(gameId, "build-road", createBuildingDto);
            default:
        }
    }

    private void setCurrentMoveId(@NotNull String gameId, String action, CreateBuildingDto createBuildingDto) {
        subscriber.subscribe(pioneersApi.postMove(tokenStorage.getGameId(), action, createBuildingDto), response -> {
            if (response.isSuccessful()) {
                if (soundService != null) {
                    try {
                        soundService.play(BUILD_PLACE);
                    } catch (Exception e) {
                        System.err.println("Fehler beim Abspielen des Sounds: " + e);
                    }
                }
                currentBuilding = Objects.requireNonNull(response.body());
                currentMoveId = currentBuilding._id();
                tokenStorage.setErrorMessage(new Label(""));
            } else {
                //in case of a failure broadcast the servers error message
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();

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
            if (response.isSuccessful() && response.body() != null) {
                //if action is founding-roll the first player on the players list in expectedMove is the player in turn
                //if action is roll then the players list in expectedMove only contains one player who is in turn
                var moves = response.body().expectedMoves();
                if (!moves.isEmpty()) {
                    this.currentMove = moves.get(0);
                    var players = currentMove.players();
                    if (!players.isEmpty()) {
                        this.currentPlayer = players.get(0);
                    } else {
                        System.err.println("No players in expectedMoves");
                        this.currentPlayer = null;
                    }
                } else {
                    System.err.println("No expected moves found");
                    this.currentMove = null;
                    this.currentPlayer = null;
                }
            } else {
                System.err.println("Failed to get state: " + response.message());
            }
        }, Throwable::printStackTrace);
    }

    public void setImages(String style) {
        bank.setImage(inGameImageRepository.getBuilding(CITY_BUILDING, style));
        bar.setImage(inGameImageRepository.getBuilding(SETTLEMENT_BUILDING, style));
        track.setImage(inGameImageRepository.getBuilding(ROAD_BUILDING, style));
        grain.setImage(inGameImageRepository.getResource(GRAIN_RESOURCE, style));
        grain1.setImage(inGameImageRepository.getResource(GRAIN_RESOURCE, style));
        grain2.setImage(inGameImageRepository.getResource(GRAIN_RESOURCE, style));
        lumber.setImage(inGameImageRepository.getResource(LUMBER_RESOURCE, style));
        lumber1.setImage(inGameImageRepository.getResource(LUMBER_RESOURCE, style));
        ore.setImage(inGameImageRepository.getResource(ORE_RESOURCE, style));
        ore1.setImage(inGameImageRepository.getResource(ORE_RESOURCE, style));
        ore2.setImage(inGameImageRepository.getResource(ORE_RESOURCE, style));
        brick.setImage(inGameImageRepository.getResource(BRICK_RESOURCE, style));
        brick2.setImage(inGameImageRepository.getResource(BRICK_RESOURCE, style));
        wool.setImage(inGameImageRepository.getResource(WOOL_RESOURCE, style));
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
        subscriber2.dispose();
        subscriber3.dispose();
    }
}