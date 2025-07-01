package de.uniks.stp25.api.dto;

public record CreateMoveDto(
        String action,
        RobberDto robber,
        ResourceCountDto resources,
        String partner,
        CreateBuildingDto building
) {
}
