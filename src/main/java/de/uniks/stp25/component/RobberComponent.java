package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@Component(view = "Robber.fxml")
public class RobberComponent extends Pane {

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

    @Inject
    public RobberComponent() {
        // Muss leer sein für Dagger
    }

    @OnInit
    public void init() {
        gameId = tokenStorage.getGameId();
        currentUserId = tokenStorage.getUserId();
    }

    public void updateGameState() {
        gameId = tokenStorage.getGameId();
        subscriber.subscribe(
                pioneersApi.getState(gameId),
                response -> {
                    if (!response.isSuccessful() || response.body().expectedMoves().isEmpty()) {
                        return;
                    }

                    ExpectedMoveDto move = response.body().expectedMoves().getFirst();
                    switch (move.action()) {
                        case "drop":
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
        int total = totalResources(player.resources());
        int toDrop = total / 2;

        // TODO: Popup mit Spinnern pro Ressource, hier Dummy
        ResourceDto drop = buildDropResources(player.resources(), toDrop);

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

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
        wsSubscriber.dispose();
    }
}
