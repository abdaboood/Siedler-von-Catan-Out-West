package de.uniks.stp25.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UpdateGameDto(
        String name,
        String owner,
        Boolean started,
        GameSettingsDto gameSettings,
        String password
) {
}
