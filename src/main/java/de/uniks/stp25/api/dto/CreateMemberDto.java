package de.uniks.stp25.api.dto;

public record CreateMemberDto(Boolean ready,
                              String color,
                              String password) {
}
