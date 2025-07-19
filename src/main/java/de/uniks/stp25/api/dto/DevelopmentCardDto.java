package de.uniks.stp25.api.dto;

public record DevelopmentCardDto(
        String type,
        boolean revealed,
        boolean locked
) {

}
