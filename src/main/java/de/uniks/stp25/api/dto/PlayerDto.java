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
                        boolean hasLongestRoad,
                        boolean hasLargestArmy,
                        ResourceCountDto previousTradeOffer,
                        List<DevelopmentCard> developmentCards,
                        //todo clarify necessity of trade status with Rames and Nima
                        double tradeStatus
) {
}
