package de.uniks.stp25.api.dto;

public record PlayerDto(String gameId,
                        String userId,
                        String color,
                        int foundingRoll,
                        ResourceDto resources,
                        RemainingBuildingDto remainingBuildings
) {
}
