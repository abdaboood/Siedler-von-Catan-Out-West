package de.uniks.stp25.api.dto;

public record CreateMoveDto(
        String action,
        RobberDto robber,
        ResourceDto resources,
        String partner,
        CreateBuildingDto building
) {
}
