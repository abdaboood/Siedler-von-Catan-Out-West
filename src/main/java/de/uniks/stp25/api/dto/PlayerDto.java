package de.uniks.stp25.api.dto;

import java.util.List;

public record PlayerDto(String gameId,
                        String userId,
                        String color,
                        Boolean active,
                        int foundingRoll,
                        ResourceDto resources,
                        RemainingBuildingDto remainingBuildings,
                        double victoryPoints,
                        double longestRoad,
                        ResourceCountDto previousTradeOffer // TODO karim: type might need to change
) {
}
