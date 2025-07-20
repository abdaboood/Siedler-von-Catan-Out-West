package de.uniks.stp25.api.dto;

import java.util.Map;

public record MonopolyMoveDto(
        String action,
        RobberDto rob,
        Map<String, Integer> resources,
        String partner,
        CreateBuildingDto building,
        String developmentCard
) {
}
