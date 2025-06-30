package de.uniks.stp25.api.dto;

public record ResourceCountDto(
        int grain,
        int brick,
        int ore,
        int lumber,
        int wool
) {
}
