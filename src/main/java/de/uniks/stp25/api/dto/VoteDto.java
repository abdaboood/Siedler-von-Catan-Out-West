package de.uniks.stp25.api.dto;

public record VoteDto(String createdAt,
                      String updatedAt,
                      String mapId,
                      String userId,
                      double score) {
}
