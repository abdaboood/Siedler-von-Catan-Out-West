package de.uniks.stp25.api.dto;

public record CreateMemberDto(Boolean ready,
                              String color,
                              Boolean spectator,
                              String password) {
}
