package de.uniks.stp25.api.dto;

public record FriendDto(String createdAt,
                        String updatedAt,
                        String _id,
                        String from,
                        String to,
                        String status) {
}
