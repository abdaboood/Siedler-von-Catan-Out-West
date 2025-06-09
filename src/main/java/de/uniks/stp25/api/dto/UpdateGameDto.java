package de.uniks.stp25.api.dto;

public record UpdateGameDto(
        String name,
        String owner,
        String password
) {
}
