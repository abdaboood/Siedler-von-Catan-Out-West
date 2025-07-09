package de.uniks.stp25.model;

import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.Point;

import java.util.*;
import java.util.stream.Collectors;

public class GameBoardModel {

    private static final int EAST = 0;
    private static final int SOUTHEAST = 1;
    private static final int SOUTHWEST = 2;
    private static final int WEST = 3;
    private static final int NORTHWEST = 4;
    private static final int NORTHEAST = 5;

    private final Map<Hex, HarborDto> harborsByHexCoords = new HashMap<>();
    private final Map<Hex, TileDto> tilesByHexCoords = new HashMap<>();
    private final Map<Set<Hex>, BuildingDto> settlementsByVertexId = new HashMap<>();
    private final Map<Set<Hex>, BuildingDto> roadsByEdgeId = new HashMap<>();
    private Point3D robberPosition;


    public Map<Set<Hex>, BuildingDto> getSettlementsByVertexId() {
        return Collections.unmodifiableMap(settlementsByVertexId);
    }

    private Hex findDesertHex() {
        return tilesByHexCoords.entrySet().stream()
                .filter(entry -> "desert".equalsIgnoreCase(entry.getValue().type())).map(Map.Entry::getKey)
                .findFirst().orElse(new Hex(0, 0, 0));
    }

    public Hex getRobberPosition() {
        if(robberPosition == null) return null;
        return new Hex((int)robberPosition.x(),(int)robberPosition.y(),(int)robberPosition.z());
    }

    public void setRobberPosition(Point3D robberPosition) {
        this.robberPosition = robberPosition;
    }

    public void initializeBoard(MapDto mapDto, List<BuildingDto> buildings) {
        tilesByHexCoords.clear();
        if (mapDto != null && mapDto.tiles() != null) {
            for (TileDto tileDto : mapDto.tiles()) {
                Hex hex = new Hex((int) tileDto.x(), (int) tileDto.z(), (int) tileDto.y());
                tilesByHexCoords.put(hex, tileDto);
            }
        }
        harborsByHexCoords.clear();
        if (mapDto != null && mapDto.harbors() != null) {
            for (HarborDto harborDto : mapDto.harbors()) {
                Hex hex = new Hex((int) harborDto.x(), (int) harborDto.z(), (int) harborDto.y());
                harborsByHexCoords.put(hex, harborDto);
            }
        }
        settlementsByVertexId.clear();
        roadsByEdgeId.clear();
        Hex desertHex = findDesertHex();
        Point3D desertPoint = new Point3D(desertHex.q,desertHex.s,desertHex.r);
        setRobberPosition(desertPoint);
    }

    public Map<Set<Hex>, BuildingDto> getRoadsByEdgeId() {
        return Collections.unmodifiableMap(roadsByEdgeId);
    }

    public Map<Hex, TileDto> getTilesByHexCoords() {
        return Collections.unmodifiableMap(tilesByHexCoords);
    }

    public boolean isVertexOccupied(Set<Hex> vertexId) {
        return settlementsByVertexId.containsKey(vertexId);
    }

    public boolean isEdgeOccupied(Set<Hex> edgeId) {
        return roadsByEdgeId.containsKey(edgeId);
    }

    public void addSettlement(Set<Hex> vertexId, BuildingDto building) {
        settlementsByVertexId.put(vertexId, building);
    }

    public void addRoad(Set<Hex> vertexId, BuildingDto building) {
        roadsByEdgeId.put(vertexId, building);
    }

    public void updateSettlement(Set<Hex> vertexId, BuildingDto building) {
        settlementsByVertexId.put(vertexId, building);
    }
    public Map<Hex, HarborDto> getHarborsByHexCoords() {
        return Collections.unmodifiableMap(harborsByHexCoords);
    }

    //todo maybe delete

    // Hafen an bestimmter Position finden
    public HarborDto getHarborAt(Hex hex) {
        return harborsByHexCoords.get(hex);
    }

    // Häfen nach Typ filtern (z.B. alle "wheat" Häfen)
    public List<HarborDto> getHarborsByType(String type) {
        return harborsByHexCoords.values().stream()
                .filter(harbor -> type.equals(harbor.type()))
                .collect(Collectors.toList());
    }

    // Prüfen ob an Position ein Hafen ist
    public boolean hasHarborAt(Hex hex) {
        return harborsByHexCoords.containsKey(hex);
    }
}
