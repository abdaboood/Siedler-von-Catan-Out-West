package de.uniks.stp25.api.dto;

public record PlayerDto(String gameId,
                        String userId,
                        String color,
                        Boolean active,
                        int foundingRoll,
                        ResourceDto resources,
                        RemainingBuildingDto remainingBuildings,
                        double victoryPoints,
                        double longestRoad,
                        Object previousTradeOffer
) {
}
