package de.uniks.stp25.model;

import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.MapDto;
import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.hex.Hex;

import java.util.*;
import java.util.stream.Collectors;

public class GameBoardModel {

    private static final int EAST = 0;
    private static final int SOUTHEAST = 1;
    private static final int SOUTHWEST = 2;
    private static final int WEST = 3;
    private static final int NORTHWEST = 4;
    private static final int NORTHEAST = 5;
    private final Map<Hex, TileDto> tilesByHexCoords = new HashMap<>();
    private final Map<Set<Hex>, BuildingDto> settlementsByVertexId = new HashMap<>();
    private final Map<Set<Hex>, BuildingDto> roadsByEdgeId = new HashMap<>();
    private Hex robberPosition;

    public GameBoardModel() {
    }

    public boolean isSettlementPlacementAllowed(Set<Hex> targetVertexId) {
        // 1. Prüfen, ob der Vertex selbst schon besetzt ist.
        if (isVertexOccupied(targetVertexId)) {
            return false;
        }

        // 2. Alle Nachbar-Vertices des Ziel-Vertices ermitteln.
        Set<Set<Hex>> neighborVertices = getNeighborVertices(targetVertexId);

        // 3. Prüfen, ob einer der Nachbar-Vertices besetzt ist.
        for (Set<Hex> neighbor : neighborVertices) {
            if (isVertexOccupied(neighbor)) {
                return false; // Abstandsregel verletzt!
            }
        }

        return true; // Platzierung ist erlaubt.
    }
// In GameBoardModel.java - Ersetze addDummyBuildings() mit Debug-Version

    // In GameBoardModel.java - Ersetze addDummyBuildings() mit funktionierender Version
// ===== COPY & PASTE: Komplette Methoden für GameBoardModel.java =====

    // ===== KORRIGIERTE & ERWEITERTE VERSION =====

    // Hauptmethode: addDummyBuildings() - jetzt mit 3 Roads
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

    // Hilfsmethode: findTileByCoordinates() (unverändert)
    private Hex findTileByCoordinates(int q, int r, int s) {
        for (Map.Entry<Hex, TileDto> entry : tilesByHexCoords.entrySet()) {
            Hex hex = entry.getKey();
            if (hex.q == q && hex.r == r && hex.s == s) {
                return hex;
            }
        }
        return null;
    }

    // KORRIGIERTE Methode: getEdgeIdFromSide()
    public Set<Hex> getEdgeIdFromSide(Hex baseHex, int side) {
        int direction;
        switch (side) {
            case 3:  // 3 Uhr
                direction = 0; // EAST ✅
                break;
            case 7:  // 9 Uhr
                direction = 2; // WEST ✅
                break;
            case 11: // 11 Uhr
                direction = 4; // NORTHWEST ✅ (KORRIGIERT: war 5)
                break;
            default:
                throw new IllegalArgumentException("Ungültiger Road-side: " + side + ". Erlaubt: 3, 7, 11");
        }

        System.out.println("   🗺️ Side " + side + " -> Direction " + direction + " (KORRIGIERT)");
        return getEdgeIdFromDirection(baseHex, direction);
    }


    public void initializeBoard(MapDto mapDto, List<BuildingDto> buildingsDto) {
        tilesByHexCoords.clear();
        if (mapDto != null && mapDto.tiles() != null) {
            for (TileDto tileDto : mapDto.tiles()) {
                Hex hex = new Hex((int) tileDto.x(), (int) tileDto.y(), (int) tileDto.z());
                tilesByHexCoords.put(hex, tileDto);
                if ("desert".equalsIgnoreCase(tileDto.type())) {
                    this.robberPosition = hex;
                }
            }
        }
        settlementsByVertexId.clear();
        roadsByEdgeId.clear();
        //        if (buildingsDto != null) {
        //            for (BuildingDto buildingDto : buildingsDto) {
        //                Hex
        // baseHex = new Hex((int) buildingDto.x(), (int) buildingDto.y(), (int) buildingDto.z());
        //                if ("settlement".equals(buildingDto.type()) || "city".equals(buildingDto.type())) {
        //                    settlementsByVertexId.put(getVertexIdFromBaseHexAndSide(baseHex, (int) buildingDto.side()), buildingDto);
        //                } else if ("road".equals(buildingDto.type())) {
        //                    roadsByEdgeId.put(getEdgeIdFromBaseHexAndSide(baseHex, (int) buildingDto.side()), buildingDto);
        //                }
        //            }
        //        }
    }

    // Ersetze die komplette initializeWithDummyData Methode in GameBoardModel.java
    public void initializeWithDummyData(MapDto mapDto) {
        initializeBoard(mapDto, new ArrayList<>());
        String dummyPlayer1 = "player1";
        this.robberPosition = findDesertHex();

        System.out.println("\n===== DEBUG: Initialisiere 6-STRASSEN-PFAD =====");

        // Startpunkt des Pfades - weit links
        Hex startHex = new Hex(0, 0, 0);

        if (tilesByHexCoords.containsKey(startHex)) {
            // Start-Gebäude
            BuildingDto startBuilding = new BuildingDto(startHex.q, startHex.r, startHex.s, "building1", 6, "settlement", "game1", dummyPlayer1);
            Set<Hex> startVertex = getVertexIdFromBaseHexAndSide(startHex, 6);
            settlementsByVertexId.put(startVertex, startBuilding);
            System.out.println("PLATZIERT: Start-Siedlung an " + startHex + " (Ecke 0).");
        }
        // === TEST: NUR EINE STRASSE (Server-Seite 7 Version) ===
        int serverSide = 7; // Direction 3 (West) = Server-Seite 7
        BuildingDto road1 = new BuildingDto(0, 0, 0, "r1", serverSide, "road", "game1", dummyPlayer1);
        roadsByEdgeId.put(getEdgeIdFromDirection(startHex, 2), road1); // Edge bleibt gleich

        // Ziel: Straße von Hex(-2, 1, 1) zu Hex(-1, 1, 0)
        //
        // WUNSCH: Adressierung als Server-Seite 7 (von der anderen Kachel aus)


        System.out.println("======== TEST: Eine Straße mit Server-konformer Seite ========");
    }

    // ZUSÄTZLICH: Hilfsmethode um Duplikate zu finden
    public void findDuplicateTokens() {
        Map<Integer, List<Hex>> tokenToHexes = new HashMap<>();

        for (Map.Entry<Hex, TileDto> entry : tilesByHexCoords.entrySet()) {
            int token = entry.getValue().numberToken();
            tokenToHexes.computeIfAbsent(token, k -> new ArrayList<>()).add(entry.getKey());
        }

        System.out.println("\nDuplizierte Tokens:");
        for (Map.Entry<Integer, List<Hex>> entry : tokenToHexes.entrySet()) {
            if (entry.getValue().size() > 1) {
                System.out.printf("Token %d kommt %d mal vor: %s\n",
                        entry.getKey(), entry.getValue().size(), entry.getValue());
            }
        }
    }


    public void analyzeBoard() {
        System.out.println("\n=== BOARD-ANALYSE ===");

        // Sortiere alle Kacheln nach Token-Nummer
        tilesByHexCoords.entrySet().stream()
                .sorted((a, b) -> Integer.compare(a.getValue().numberToken(), b.getValue().numberToken()))
                .forEach(entry -> {
                    Hex hex = entry.getKey();
                    TileDto tile = entry.getValue();
                    System.out.printf("Token %2d: Hex(%2d,%2d,%2d) -> %s\n",
                            tile.numberToken(), hex.q, hex.r, hex.s, tile.type());
                });

        // Finde Kachel mit Token 10
        System.out.println("\n10er Kacheln:");
        tilesByHexCoords.entrySet().stream()
                .filter(e -> e.getValue().numberToken() == 10)
                .forEach(e -> {
                    System.out.printf("  %s bei %s\n", e.getValue().type(), e.getKey());
                });
    }

    private Hex findDesertHex() {
        return tilesByHexCoords.entrySet().stream()
                .filter(entry -> "desert".equalsIgnoreCase(entry.getValue().type())).map(Map.Entry::getKey)
                .findFirst().orElse(new Hex(0, 0, 0));
    }

    public Map<Hex, TileDto> getTilesByHexCoords() {
        return Collections.unmodifiableMap(tilesByHexCoords);
    }

    public Map<Set<Hex>, BuildingDto> getSettlementsByVertexId() {
        return Collections.unmodifiableMap(settlementsByVertexId);
    }

    public Map<Set<Hex>, BuildingDto> getRoadsByEdgeId() {
        return Collections.unmodifiableMap(roadsByEdgeId);
    }

    public Hex getRobberPosition() {
        return robberPosition;
    }

    /**
     * Berechnet die Vertex-ID (Set von 3 Hexagonen) für eine Eckenposition.
     * <p>
     * KORRIGIERT: Die Nachbar-Zuordnungen waren vertauscht!
     * - Position 0 (12 Uhr): Obere Ecke → teilt sich mit nördlichen Nachbarn
     * - Position 6 (6 Uhr): Untere Ecke → teilt sich mit südlichen Nachbarn
     */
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


    // Hilfsmethode, um alle Nachbarn eines Vertex zu finden.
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

    // Hilfsmethoden für Tests und Debugging
    public TileDto getTile(Hex hex) {
        return tilesByHexCoords.get(hex);
    }

    public boolean isVertexOccupied(Set<Hex> vertexId) {
        return settlementsByVertexId.containsKey(vertexId);
    }

    public boolean isEdgeOccupied(Set<Hex> edgeId) {
        return roadsByEdgeId.containsKey(edgeId);
    }
}
