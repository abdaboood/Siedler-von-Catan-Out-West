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

    public boolean isVertexOccupied(Set<Hex> vertexId) {
        return settlementsByVertexId.containsKey(vertexId);
    }

    public boolean isEdgeOccupied(Set<Hex> edgeId) {
        return roadsByEdgeId.containsKey(edgeId);
    }
}
