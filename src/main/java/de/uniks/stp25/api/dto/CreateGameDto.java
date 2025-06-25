package de.uniks.stp25.api.dto;

public record CreateGameDto(String name,
                            boolean started,
                            GameSettingsDto settings,
                            String password) {
}
