package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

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


    @Inject
    public RobberComponent() {
        // Muss leer sein für Dagger
    }

    @OnInit
    public void init() {
        this.setVisible(false);
        gameId = tokenStorage.getGameId();
        currentUserId = tokenStorage.getUserId();
    }

    @OnRender
    public void render() {
        woolP.setOnMouseClicked(event -> {
            if (woolCount < 0) {
                woolCount += 1;
            }
        });
        woolM.setOnMouseClicked(event -> {
            if (woolCount > -getMaxResource("wool") && totalDropped() < dropTarget()) {
                woolCount -= 1;
            }
        });
        grainP.setOnMouseClicked(event -> {
            if (grainCount < 0) {
                grainCount += 1;
            }
        });
        grainM.setOnMouseClicked(event -> {
            if (grainCount > -getMaxResource("grain") && totalDropped() < dropTarget()) {
                grainCount -= 1;
            }
        });
        oreP.setOnMouseClicked(event -> {
            if (oreCount < 0) {
                oreCount += 1;
            }
        });
        oreM.setOnMouseClicked(event -> {
            if (oreCount > -getMaxResource("ore") && totalDropped() < dropTarget()) {
                oreCount -= 1;
            }
        });
        brickP.setOnMouseClicked(event -> {
            if (brickCount < 0) {
                brickCount += 1;
            }
        });
        brickM.setOnMouseClicked(event -> {
            if (brickCount > -getMaxResource("brick") && totalDropped() < dropTarget()) {
                brickCount -= 1;
            }
        });
        lumberP.setOnMouseClicked(event -> {
            if (lumberCount < 0) {
                lumberCount += 1;
            }
        });
        lumberM.setOnMouseClicked(event -> {
            if (lumberCount > -getMaxResource("lumber") && totalDropped() < dropTarget()) {
                lumberCount -= 1;
            }
        });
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
                            this.action = "drop";
                            this.setVisible(true);
                            dropCardsPhase();
                            break;
                        case "rob":
                            placeRobberPhase();
                            break;
                        default:
                    }
                }
        );
    }

    private void dropCardsPhase() {
        subscriber.subscribe(
                pioneersApi.getPlayers(gameId),
                response -> {
                    playersToDropCards = new ArrayList<>();
                    for (PlayerDto player : response.body()) {
                        int totalResources = totalResources(player.resources());
                        if (totalResources > 7) {
                            playersToDropCards.add(player);
                        }
                    }

                    PlayerDto me = playersToDropCards.stream()
                            .filter(p -> p.userId().equals(currentUserId))
                            .findFirst()
                            .orElse(null);

                    if (me != null) {
                        showDropPopupAndPostMove(me);
                    } else {
                        updateGameState();
                    }
                }
        );
    }

    private void showDropPopupAndPostMove(PlayerDto player) {
        currentPlayerTotalResources();
        int total = totalResources(player.resources());
        int toDrop = total / 2;

        // TODO: Popup mit Spinnern pro Ressource, hier Dummy
        ResourceDto drop = buildDropResources(player.resources(), toDrop);
        currentPlayer = player;

        subscriber.subscribe(
                pioneersApi.postMove(gameId, "drop", null, currentRobber, drop, null),
                response -> {
                    if (response.isSuccessful()) {
                        updateGameState();
                    }
                }
        );
    }

    private ResourceDto buildDropResources(ResourceDto res, int toDrop) {
        int grain = 0, brick = 0, ore = 0, lumber = 0, wool = 0;
        int dropped = 0;

        while (dropped < toDrop) {
            if (res.brick() > -brick && dropped < toDrop) {
                brick--;
                dropped++;
            }
            if (res.grain() > -grain && dropped < toDrop) {
                grain--;
                dropped++;
            }
            if (res.ore() > -ore && dropped < toDrop) {
                ore--;
                dropped++;
            }
            if (res.lumber() > -lumber && dropped < toDrop) {
                lumber--;
                dropped++;
            }
            if (res.wool() > -wool && dropped < toDrop) {
                wool--;
                dropped++;
            }
        }

        int total = grain + brick + ore + lumber + wool;

        return new ResourceDto(total, grain, brick, ore, lumber, wool);
    }

    private int totalResources(ResourceDto res) {
        return res.brick() + res.lumber() + res.grain() + res.wool() + res.ore();
    }

    private void placeRobberPhase() {
        updateLocation();
        if (lastClickedLocation == null) return;

        RobberDto rob = new RobberDto(locX, locY, locZ, targetId);
        subscriber.subscribe(
                pioneersApi.postMove(gameId, "rob", null, rob, null, null),
                response -> {
                    if (response.isSuccessful()) {
                        currentRobber = response.body().robber();
                        currentRobberTile = location.getTile();
                        updateGameState();
                    }
                }
        );
    }

    private void updateLocation() {
        lastClickedLocation = location.getLastClickedLocation();
        if (lastClickedLocation != null) {
            locX = lastClickedLocation.hex().q;
            locY = lastClickedLocation.hex().s;
            locZ = lastClickedLocation.hex().r;
        }
    }

    private int dropTarget() {
        // Beispiel: Spieler soll Hälfte der Ressourcen abgeben
        int total = currentPlayerTotalResources();
        return total / 2;
    }

    private int currentPlayerTotalResources() {
        return currentPlayer != null ? totalResources(currentPlayer.resources()) : 0;
    }

    private int getMaxResource(String type) {
        if (currentPlayer == null) return 0;
        return switch (type) {
            case "wool" -> currentPlayer.resources().wool();
            case "grain" -> currentPlayer.resources().grain();
            case "ore" -> currentPlayer.resources().ore();
            case "brick" -> currentPlayer.resources().brick();
            case "lumber" -> currentPlayer.resources().lumber();
            default -> 0;
        };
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
