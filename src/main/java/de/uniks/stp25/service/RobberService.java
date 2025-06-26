//package de.uniks.stp25.service;
//
//import de.uniks.stp25.api.PioneersApi;
//import de.uniks.stp25.api.dto.*;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.core.Single;
//import retrofit2.Response;
//
//import javax.inject.Inject;
//import java.util.*;
//import java.util.stream.Collectors;
//
//public class RobberService {
//
//    private final PioneersApi api;
//
//    @Inject
//    public RobberService(PioneersApi api) {
//        this.api = api;
//    }
//
//    // Hilfsmethode: Berechnet Gesamtanzahl Ressourcen
//    private int totalResources(ResourceDto res) {
//        return res.grain() + res.brick() + res.ore() + res.lumber() + res.wool();
//    }
//
//    /**
//     * Gibt Spieler zurück, die mehr als 7 Ressourcen haben (müssen abgeben).
//     */
//    public Single<List<PlayerDto>> getPlayersThatMustDropCards(String gameId) {
//        return api.getPlayers(gameId)
//                .firstOrError()
//                .map(Response::body)
//                .map(players -> players.stream()
//                        .filter(p -> totalResources(p.resources()) > 7)
//                        .collect(Collectors.toList()));
//    }
//
//    /**
//     * Findet Spieler, die ein Gebäude in der Nähe eines Tiles haben.
//     */
//    public Single<Set<String>> getPotentialRobTargets(String gameId, double tileX, double tileY, double tileZ, String currentUserId) {
//        return api.getBuildings(gameId)
//                .firstOrError()
//                .map(Response::body)
//                .map(buildings -> buildings.stream()
//                        .filter(b -> isAdjacent(tileX, tileY, tileZ, b.x(), b.y(), b.z()))
//                        .map(BuildingDto::owner)
//                        .filter(owner -> !owner.equals(currentUserId)) // darf sich selbst nicht bestehlen
//                        .collect(Collectors.toSet()));
//    }
//
//    /**
//     * Schickt den Räuber-Move an den Server.
//     */
//    public Observable<Response<MoveDto>> moveRobber(String gameId, double x, double y, double z, String targetId, ResourceDto droppedResources) {
//        RobDto robDto = new RobDto((int) x, (int) y, (int) z, targetId);
//        return api.postMove(gameId, "robber", robDto, droppedResources);
//    }
//
//    /**
//     * Prüft, ob ein Gebäude an ein Hexfeld angrenzt (sehr einfache Näheprüfung).
//     * Hier können noch präzisere Geometrie-Regeln eingeführt werden.
//     */
//    private boolean isAdjacent(double tileX, double tileY, double tileZ, double bX, double bY, double bZ) {
//        // Beispiel: innerhalb eines Abstandes von 1 auf allen Achsen
//        return Math.abs(tileX - bX) <= 1 &&
//                Math.abs(tileY - bY) <= 1 &&
//                Math.abs(tileZ - bZ) <= 1;
//    }
//}
