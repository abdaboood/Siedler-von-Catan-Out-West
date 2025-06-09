package de.uniks.stp25.api.dto;

public record UpdateUserDto (
        String name,
        String status,
        String avatar,
        String password){
}

