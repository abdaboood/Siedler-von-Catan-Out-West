package de.uniks.stp25.api.dto;

public record Member(String createdAt,
                     String updatedAt,
                     String gameId,
                     String userId,
                     Boolean ready,
                     String color,
                     boolean spectator) {
}
