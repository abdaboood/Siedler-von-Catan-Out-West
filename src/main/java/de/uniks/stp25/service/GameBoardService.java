package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.MapDto;
import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.model.GameBoardModel;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.*;
import java.util.stream.Collectors;

import static de.uniks.stp25.util.TileConfig.*;

@Singleton
public class GameBoardService {

    private final PioneersApi pioneersApi;
    private final GameBoardModel gameBoardModel;
    private String gameId;
    private boolean isLoading = false;

    private Map<Hex, TileDto> tilesByHexCoords;
    private Map<Set<Hex>, BuildingDto> settlementsByVertexId;
    private Map<Set<Hex>, BuildingDto> roadsByEdgeId;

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
//            System.out.println("Rohdaten von der API empfangen.");
//            System.out.println("Map-Daten: " + map);
            if (!dummyMode) {
//                System.out.println("Buildings-Daten: " + buildings);
            }

            if (map != null) {
                if (dummyMode) {
                    // ERWEITERT: Dummy-Modus - initialisiere mit leeren Buildings und füge dann Dummy-Daten hinzu
                    gameBoardModel.initializeBoard(map, Collections.emptyList());
                    addDummyBuildings();
                    System.out.println("🎯 Spielbrett mit Dummy-Gebäuden initialisiert.");
                } else {
                    // Normal-Modus: wie bisher
                    gameBoardModel.initializeBoard(map, buildings);
//                    System.out.println("Spielbrett erfolgreich initialisiert.");
                }
                this.roadsByEdgeId = gameBoardModel.getRoadsByEdgeId();
                this.settlementsByVertexId = gameBoardModel.getSettlementsByVertexId();
                this.tilesByHexCoords = gameBoardModel.getTilesByHexCoords();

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
                if (this.gameBoardModel.getTilesByHexCoords().containsKey(hex)) {
                    // Für existierende Hexes: Nutze Model-Methode
                    calculatedVertexId = getVertexIdFromBaseHexAndSide(hex, serverSide);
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

    public boolean isSettlementPlacementAllowed(Set<Hex> targetVertexId) {
        //TODO derweil wird nicht ueberprueft, ob der Spieler in Reichweite ist - nur ob das Feld an sich legitim ist
        if (gameBoardModel.isVertexOccupied(targetVertexId)) {
            return false;
        }

        // 2. Alle Nachbar-Vertices des Ziel-Vertices ermitteln.
        Set<Set<Hex>> neighborVertices = getNeighborVertices(targetVertexId);

        // 3. Prüfen, ob einer der Nachbar-Vertices besetzt ist.
        for (Set<Hex> neighbor : neighborVertices) {
            if (gameBoardModel.isVertexOccupied(neighbor)) {
                return false; // Abstandsregel verletzt!
            }
        }

        return true; // Platzierung ist erlaubt.
    }

    public void addDummyBuildings() {
        System.out.println("\n🏘️ Füge 3 Settlements + 3 Roads hinzu...");

        String dummyPlayer = "dummy_player";
        String dummyGame = "dummy_game";

        // SETTLEMENTS (unverändert)

        // 1. Settlement auf Kachel (0,-2,2) side 0
        Hex tile1 = findTileByCoordinates(0, -2, 2);
        if (tile1 != null) {
            BuildingDto settlement1 = new BuildingDto(
                    0, -2, 2, "dummy_settlement_1", 0, "settlement", dummyGame, dummyPlayer
            );
            try {
                Set<Hex> vertexId1 = getVertexIdFromBaseHexAndSide(tile1, 0);
                settlementsByVertexId.put(vertexId1, settlement1);
                System.out.println("✅ Settlement 1 platziert: (0,-2,2) [" + tilesByHexCoords.get(tile1).type() + "] side 0");
            } catch (Exception e) {
                System.err.println("❌ Fehler bei Settlement 1: " + e.getMessage());
            }
        } else {
            System.err.println("❌ Kachel (0,-2,2) nicht gefunden!");
        }

        // 2. Settlement auf Kachel (-1,-1,2) side 6
        Hex tile2 = findTileByCoordinates(-1, -1, 2);
        if (tile2 != null) {
            BuildingDto settlement2 = new BuildingDto(
                    -1, -1, 2, "dummy_settlement_2", 6, "settlement", dummyGame, dummyPlayer
            );
            try {
                Set<Hex> vertexId2 = getVertexIdFromBaseHexAndSide(tile2, 6);
                settlementsByVertexId.put(vertexId2, settlement2);
                System.out.println("✅ Settlement 2 platziert: (-1,-1,2) [" + tilesByHexCoords.get(tile2).type() + "] side 6");
            } catch (Exception e) {
                System.err.println("❌ Fehler bei Settlement 2: " + e.getMessage());
            }
        } else {
            System.err.println("❌ Kachel (-1,-1,2) nicht gefunden!");
        }

        // 3. Settlement auf Kachel (1,0,-1) side 0
        Hex tile3 = findTileByCoordinates(1, 0, -1);
        if (tile3 != null) {
            BuildingDto settlement3 = new BuildingDto(
                    1, 0, -1, "dummy_settlement_3", 0, "settlement", dummyGame, dummyPlayer
            );
            try {
                Set<Hex> vertexId3 = getVertexIdFromBaseHexAndSide(tile3, 0);
                settlementsByVertexId.put(vertexId3, settlement3);
                System.out.println("✅ Settlement 3 platziert: (1,0,-1) [" + tilesByHexCoords.get(tile3).type() + "] side 0");
            } catch (Exception e) {
                System.err.println("❌ Fehler bei Settlement 3: " + e.getMessage());
            }
        } else {
            System.err.println("❌ Kachel (1,0,-1) nicht gefunden!");
        }

        // ROADS (erweitert + korrigiert)

        // 4. Road auf Kachel (-2,0,2) side 3 (KORREKT)
        Hex roadTile1 = findTileByCoordinates(-2, 0, 2);
        if (roadTile1 != null) {
            BuildingDto road1 = new BuildingDto(
                    -2, 0, 2, "dummy_road_1", 3, "road", dummyGame, dummyPlayer
            );
            try {
                Set<Hex> edgeId1 = getEdgeIdFromSide(roadTile1, 3);
                roadsByEdgeId.put(edgeId1, road1);
                System.out.println("✅ Road 1 platziert: (-2,0,2) [" + tilesByHexCoords.get(roadTile1).type() + "] side 3 (3 Uhr)");
            } catch (Exception e) {
                System.err.println("❌ Fehler bei Road 1: " + e.getMessage());
            }
        } else {
            System.err.println("❌ Kachel (-2,0,2) für Road nicht gefunden!");
        }

        // 5. Road auf Kachel (1,0,-1) side 11 (KORRIGIERT)
        Hex roadTile2 = findTileByCoordinates(1, 0, -1);
        if (roadTile2 != null) {
            BuildingDto road2 = new BuildingDto(
                    1, 0, -1, "dummy_road_2", 11, "road", dummyGame, dummyPlayer
            );
            try {
                Set<Hex> edgeId2 = getEdgeIdFromSide(roadTile2, 11);
                roadsByEdgeId.put(edgeId2, road2);
                System.out.println("✅ Road 2 platziert: (1,0,-1) [" + tilesByHexCoords.get(roadTile2).type() + "] side 11 (11 Uhr) - KORRIGIERT");
            } catch (Exception e) {
                System.err.println("❌ Fehler bei Road 2: " + e.getMessage());
            }
        } else {
            System.err.println("❌ Kachel (1,0,-1) für Road nicht gefunden!");
        }

        // 6. NEU: Road auf Kachel (0,1,-1) side 7
        Hex roadTile3 = findTileByCoordinates(0, 1, -1);
        if (roadTile3 != null) {
            BuildingDto road3 = new BuildingDto(
                    0, 1, -1, "dummy_road_3", 7, "road", dummyGame, dummyPlayer
            );
            try {
                Set<Hex> edgeId3 = getEdgeIdFromSide(roadTile3, 7);
                roadsByEdgeId.put(edgeId3, road3);
                System.out.println("✅ Road 3 platziert: (0,1,-1) [" + tilesByHexCoords.get(roadTile3).type() + "] side 7 (9 Uhr) - NEU");
            } catch (Exception e) {
                System.err.println("❌ Fehler bei Road 3: " + e.getMessage());
            }
        } else {
            System.err.println("❌ Kachel (0,1,-1) für Road nicht gefunden!");
        }

        System.out.println("🎯 Dummy-Gebäude fertig: " + settlementsByVertexId.size() + " Settlements, " + roadsByEdgeId.size() + " Roads");
    }

    private Hex findTileByCoordinates(int q, int r, int s) {
        for (Map.Entry<Hex, TileDto> entry : tilesByHexCoords.entrySet()) {
            Hex hex = entry.getKey();
            if (hex.q == q && hex.r == r && hex.s == s) {
                return hex;
            }
        }
        return null;
    }

    public Set<Hex> getEdgeIdFromSide(Hex baseHex, int side) {
        int direction = switch (side) {
            case 3 ->  // 3 Uhr
                    0; // EAST ✅
            case 7 ->  // 9 Uhr
                    2; // WEST ✅
            case 11 -> // 11 Uhr
                    4; // NORTHWEST ✅ (KORRIGIERT: war 5)
            default -> throw new IllegalArgumentException("Ungültiger Road-side: " + side + ". Erlaubt: 3, 7, 11");
        };

//        System.out.println("   🗺️ Side " + side + " -> Direction " + direction + " (KORRIGIERT)");
        return getEdgeIdFromDirection(baseHex, direction);
    }


    public Set<Hex> getVertexIdFromBaseHexAndSide(Hex baseHex, int side) {
        Set<Hex> vertexHexes = new HashSet<>(Set.of(baseHex));
        if (side == 0) { // 12-Uhr-Ecke
            vertexHexes.add(baseHex.neighbor(NORTHWEST));
            vertexHexes.add(baseHex.neighbor(NORTHEAST));
        } else if (side == 6) { // 6-Uhr-Ecke
            vertexHexes.add(baseHex.neighbor(SOUTHEAST));
            vertexHexes.add(baseHex.neighbor(SOUTHWEST));
        } else {
            throw new IllegalArgumentException("Invalid side for settlement/city: " + side);
        }
        return createSortedHexSet(vertexHexes);
    }

    public Set<Set<Hex>> getNeighborVertices(Set<Hex> vertexId) {
        Set<Set<Hex>> neighbors = new HashSet<>();
        // Jeder Vertex besteht aus 3 Hexagons. Finde für jedes dieser Hexagons
        // die zwei anliegenden Vertices.
        for (Hex hex : vertexId) {
            for (int i = 0; i < 6; i++) {
                // Ein Vertex wird durch die Ecken von 3 Hexagons gebildet.
                // Die Nachbar-Ecken sind immer um 60 Grad verschoben.
                Set<Hex> neighborVertex = getVertexIdFromBaseHexAndSide(hex, (i * 2) % 12);
                if (!neighborVertex.equals(vertexId)) { // Nicht den Vertex selbst hinzufügen
                    neighbors.add(neighborVertex);
                }
            }
        }
        return neighbors;
    }

    public Set<Hex> getEdgeIdFromDirection(Hex baseHex, int direction) {
        if (direction < 0 || direction > 5) {
            throw new IllegalArgumentException("Direction for edge must be between 0 and 5, but was: " + direction);
        }
        Set<Hex> edgeHexes = new HashSet<>(Set.of(baseHex));
        edgeHexes.add(baseHex.neighbor(direction));
        return createSortedHexSet(edgeHexes);
    }

    private Set<Hex> createSortedHexSet(Set<Hex> hexes) {
        return hexes.stream().sorted(Comparator.comparingInt((Hex h) -> h.q).thenComparingInt(h -> h.r))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

}