package de.uniks.stp25.api.dto;

public record CreateMoveDto(
        String action,
        RobberDto rob,
        ResourceCountDto resources,
        String partner,
        CreateBuildingDto building,
        DevelopmentCard developmentCard
) {
}
