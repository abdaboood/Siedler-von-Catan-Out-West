package de.uniks.stp25.api.dto;


import java.util.List;

public record StateDto(String updatedAt,
                       String gameId,
                       List<ExpectedMoveDto> expectedMoves,
                       Point3D robberPosition,
                       String winner) {
}
