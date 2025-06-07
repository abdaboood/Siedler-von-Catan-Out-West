package de.uniks.stp25.api.dto;

import java.util.List;

public record CreateMoveDto(
        String action,
        CreateBuildingDto building
) {
}
