package de.uniks.stp25.api.dto;

public record Vote(String createdAt,
                   String updatedAt,
                   String mapId,
                   String userId,
                   double score) {
}
