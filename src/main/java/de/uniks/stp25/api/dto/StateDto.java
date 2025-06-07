package de.uniks.stp25.api.dto;

public record StateDto(String updatedAt,
                       String gameId,
                       ExpectedMoveDto expectedMoves) {
}
