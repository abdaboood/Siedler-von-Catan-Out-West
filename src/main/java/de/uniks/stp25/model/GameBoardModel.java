package de.uniks.stp25.model;

import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.MapDto;
import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.hex.Hex;

import java.util.*;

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


    public Map<Set<Hex>, BuildingDto> getSettlementsByVertexId() {
        return Collections.unmodifiableMap(settlementsByVertexId);
    }

    private Hex findDesertHex() {
        return tilesByHexCoords.entrySet().stream()
                .filter(entry -> "desert".equalsIgnoreCase(entry.getValue().type())).map(Map.Entry::getKey)
                .findFirst().orElse(new Hex(0, 0, 0));
    }

    public Hex getRobberPosition() {
        return robberPosition;
    }

    public void initializeBoard(MapDto mapDto, List<BuildingDto> buildingsDto) {
        tilesByHexCoords.clear();
        if (mapDto != null && mapDto.tiles() != null) {
            for (TileDto tileDto : mapDto.tiles()) {
                Hex hex = new Hex((int) tileDto.x(), (int) tileDto.z(), (int) tileDto.y());
                tilesByHexCoords.put(hex, tileDto);
                if ("desert".equalsIgnoreCase(tileDto.type())) {
                    //TODO getState Robber Position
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

}
