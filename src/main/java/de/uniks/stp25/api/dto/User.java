package de.uniks.stp25.api.dto;

public record User(
        String createdAt,
        String updatedAt,
        String _id,
        String name,
        String status,
        String avatar

) {
}

