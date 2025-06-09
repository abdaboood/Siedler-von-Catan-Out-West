package de.uniks.stp25.api.dto;

public record Message(
        String createdAt,
        String updatedAt,
        String _id,
        String sender,
        String body
) {
}

