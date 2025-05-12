package de.uniks.stp25.api.dto;

public record GameDto(
        String id,
        String name,
        String owner,
        int member
) {
}
