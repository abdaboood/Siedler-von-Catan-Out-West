package de.uniks.stp25.api.dto;

public record CreateMoveV4Dto(
        String action,
        RobberDto rob,
        ResourceCountDto resources,
        String partner,
        CreateBuildingDto building,
        String developmentCard
) {
}
