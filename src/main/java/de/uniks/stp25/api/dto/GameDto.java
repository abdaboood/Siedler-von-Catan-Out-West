package de.uniks.stp25.api.dto;

public record GameDto(
        String createdAt,
        String updatedAt,
        String _id,
        String name,
        String owner,
        int members,
        boolean started,
        GameSettingsDto gameSettings
) {
}
