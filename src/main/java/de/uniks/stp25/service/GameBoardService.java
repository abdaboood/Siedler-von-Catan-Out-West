package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.MapDto;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.model.GameBoardModel;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Singleton
public class GameBoardService {

    private final PioneersApi pioneersApi;
    private final GameBoardModel gameBoardModel;
    private String gameId;
    private boolean isLoading = false;

    // NEU: Dummy-Modus Flag
    private boolean dummyMode = false;

    @Inject
    public GameBoardService(PioneersApi pioneersApi) {
        this.pioneersApi = pioneersApi;
        this.gameBoardModel = new GameBoardModel();
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public GameBoardModel getGameBoardModel() {
        return gameBoardModel;
    }


    public Observable<Boolean> loadAllGameBoardData() {
        if (isLoading) return Observable.just(false);
        if (gameId == null || gameId.isEmpty()) {
            return Observable.error(new IllegalStateException("GameId must be set before loading data"));
        }
        isLoading = true;

        Observable<MapDto> mapObservable = pioneersApi.getMap(gameId)
                .subscribeOn(Schedulers.io())
                .map(response -> response.isSuccessful() ? response.body() : null);

        // ERWEITERT: Buildings Observable je nach Modus
        Observable<List<BuildingDto>> buildingsObservable;

        if (dummyMode) {
            System.out.println("🎯 GameBoardService: Lade Dummy-Daten statt Server-Buildings");
            // Dummy-Modus: Erstelle leere Liste, Dummy-Gebäude werden später hinzugefügt
            buildingsObservable = Observable.just(Collections.emptyList());
        } else {
            // Normal-Modus: Lade echte Buildings vom Server
            buildingsObservable = pioneersApi.getBuildings(gameId)
                    .subscribeOn(Schedulers.io())
                    .map(response -> response.isSuccessful() ? response.body() : Collections.emptyList());
        }

        return Observable.zip(mapObservable, buildingsObservable, (map, buildings) -> {
            // Die Rohdaten werden direkt in die Konsole ausgegeben.
            System.out.println("Rohdaten von der API empfangen.");
            System.out.println("Map-Daten: " + map);
            if (!dummyMode) {
                System.out.println("Buildings-Daten: " + buildings);
            }

            if (map != null) {
                if (dummyMode) {
                    // ERWEITERT: Dummy-Modus - initialisiere mit leeren Buildings und füge dann Dummy-Daten hinzu
                    gameBoardModel.initializeBoard(map, Collections.emptyList());
                    gameBoardModel.addDummyBuildings();
                    System.out.println("🎯 Spielbrett mit Dummy-Gebäuden initialisiert.");
                } else {
                    // Normal-Modus: wie bisher
                    gameBoardModel.initializeBoard(map, buildings);
                    System.out.println("Spielbrett erfolgreich initialisiert.");
                }
                return true;
            }
            System.out.println("Warnung: Map-Daten waren null. Spielbrett konnte nicht initialisiert werden.");
            return false;
        }).doFinally(() -> isLoading = false);
    }


    // 🧮 HEX MATHEMATIK

    public Hex calculateNeighbor(Hex hex, int direction) {
        // Standard Hex-Grid Nachbar-Mathematik
        int[][] directions = {
                {+1, 0, -1},  // 0: EAST
                {+1, -1, 0},  // 1: SOUTHEAST
                {0, -1, +1},  // 2: SOUTHWEST
                {-1, 0, +1},  // 3: WEST
                {-1, +1, 0},  // 4: NORTHWEST
                {0, +1, -1}   // 5: NORTHEAST
        };
        int[] dir = directions[direction];
        return new Hex(hex.q + dir[0], hex.r + dir[1], hex.s + dir[2]);
    }

    public Set<Hex> calculateVertexWithGhosts(Hex baseHex, int vertexIndex) {
        // Berechne die 3 Hexes für einen Vertex (auch Ghost-Hexes)
        Set<Hex> vertexHexes = new HashSet<>();
        vertexHexes.add(baseHex);

        // Vertex-Nachbarn basierend auf Vertex-Index (0-5)
        int[] neighborDirections = getVertexNeighborDirections(vertexIndex);
        for (int direction : neighborDirections) {
            Hex neighbor = calculateNeighbor(baseHex, direction);
            vertexHexes.add(neighbor);
        }

        return vertexHexes;
    }

    public Set<Hex> calculateEdgeWithGhosts(Hex baseHex, int edgeIndex) {
        // Edge = 2 Hexes (baseHex + Nachbar in entsprechender Richtung)
        Hex neighbor = calculateNeighbor(baseHex, edgeIndex);
        return Set.of(baseHex, neighbor);
    }

    public int[] getVertexNeighborDirections(int vertexIndex) {
        // Jeder Vertex hat 2 Nachbar-Richtungen
        switch (vertexIndex) {
            case 0:
                return new int[]{4, 5}; // NORTHWEST, NORTHEAST
            case 1:
                return new int[]{5, 0}; // NORTHEAST, EAST
            case 2:
                return new int[]{0, 1}; // EAST, SOUTHEAST
            case 3:
                return new int[]{1, 2}; // SOUTHEAST, SOUTHWEST
            case 4:
                return new int[]{2, 3}; // SOUTHWEST, WEST
            case 5:
                return new int[]{3, 4}; // WEST, NORTHWEST
            default:
                return new int[]{};
        }
    }

    //    // 🗺️ KOORDINATEN MAPPING
    public int sideToVertexIndex(int side) {
        return switch (side) {
            case 0 -> 0;   // Server-Side 0 → Vertex-Index 0
            case 6 -> 3;   // Server-Side 6 → Vertex-Index 3
            default -> 0;
        };
    }

    public int serverSideToDirection(double serverSide) {
        return switch ((int) serverSide) {
            case 3 ->  // 3 Uhr
                    0; // EAST ✅
            case 7 ->  // 7 Uhr
                    2; // SOUTHWEST ✅ (KORRIGIERT: war 3)
            case 11 -> // 11 Uhr
                    4; // NORTHWEST ✅
            default -> {
                System.err.println("⚠️ UNBEKANNTE SERVER-SEITE: " + serverSide);
                yield 0;
            }
        };
    }

    public int sideToDirection(int side) {
        return switch (side) {
            case 3 -> 0;   // EAST
            case 7 -> 4;   // SOUTHWEST
            case 11 -> 2;  // NORTHWEST
            default -> 0;
        };
    }

    public boolean isEdgeTile(Hex hex) { // Berechne Distanz vom Zentrum: (|q| + |r| + |s|) / 2
        int tileDistance = (Math.abs(hex.q) + Math.abs(hex.r) + Math.abs(hex.s)) / 2;

        // Finde maximale Distanz im Board
        int maxDistance = gameBoardModel.getTilesByHexCoords().keySet().stream()
                .mapToInt(h -> (Math.abs(h.q) + Math.abs(h.r) + Math.abs(h.s)) / 2)
                .max().orElse(0);

        // Rand-Tile = Tile mit maximaler Distanz
        return tileDistance == maxDistance;
    }

    // 🔍 SERVER HEX FINDER
    public HexSidePair findServerHexForVertex(Set<Hex> vertexId) {  // Für jedes Hex im Vertex (sollten 3 sein)
        for (Hex hex : vertexId) {
            // Prüfe alle gültigen Vertex-Server-Sides (0, 6)
            for (int serverSide : new int[]{0, 6}) {
                // Berechne welchen Vertex diese Hex-Side-Kombination repräsentiert
                Set<Hex> calculatedVertexId;
                if (getGameBoardModel().getTilesByHexCoords().containsKey(hex)) {
                    // Für existierende Hexes: Nutze Model-Methode
                    calculatedVertexId = getGameBoardModel().getVertexIdFromBaseHexAndSide(hex, serverSide);
                } else {
                    // Für Ghost-Hexes: Nutze eigene Berechnung
                    int vertexIndex = sideToVertexIndex(serverSide);
                    calculatedVertexId = calculateVertexWithGhosts(hex, vertexIndex);
                }

                // Wenn dieser berechnete Vertex mit dem aktuellen übereinstimmt
                if (calculatedVertexId.equals(vertexId)) {
                    return new HexSidePair(hex, serverSide);
                }
            }
        }
        return null;
    }

    public HexSidePair findServerHexForEdge(Set<Hex> edgeId) {
//         Für jedes Hex in der Edge (sollten 2 sein)
        for (Hex hex : edgeId) {
            // Prüfe alle gültigen Edge-Server-Sides (3, 7, 11)
            for (int serverSide : new int[]{3, 7, 11}) {
                // Berechne welche Edge diese Hex-Side-Kombination repräsentiert
                int direction = sideToDirection(serverSide);
                Set<Hex> calculatedEdgeId = calculateEdgeWithGhosts(hex, direction);

                // Wenn diese berechnete Edge mit der aktuellen übereinstimmt
                if (calculatedEdgeId.equals(edgeId)) {
                    return new HexSidePair(hex, serverSide);
                }
            }
        }
        return null; // Sollte nie passieren
    }

}