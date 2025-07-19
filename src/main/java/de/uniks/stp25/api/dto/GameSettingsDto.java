package de.uniks.stp25.api.dto;

public record GameSettingsDto(
        int mapRadius,
        int victoryPoints,
        String mapTemplate,
        boolean roll7,
        int startingResources
) {
}
