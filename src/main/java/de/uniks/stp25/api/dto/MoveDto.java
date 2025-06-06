package de.uniks.stp25.api.dto;

public record MoveDto(String _id,
                      String createdAt,
                      String gameId,
                      String userId,
                      String action,
                      int roll,
                      String building) {
}
