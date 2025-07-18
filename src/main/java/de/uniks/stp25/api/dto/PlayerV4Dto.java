package de.uniks.stp25.api.dto;

import java.util.List;

public record PlayerV4Dto(String gameId,
                          String userId,
                          String color,
                          Boolean active,
                          int foundingRoll,
                          ResourceDto resources,
                          RemainingBuildingDto remainingBuildings,
                          double victoryPoints,
                          double longestRoad,
                          List<DevelopmentCardDto> developmentCards

) {
}
