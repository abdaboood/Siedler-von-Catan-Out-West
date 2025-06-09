package de.uniks.stp25.api.dto;

import java.util.List;

public record LoginResultDto(String createdAt,
                             String updatedAt,
                             String _id,
                             String name,
                             String status,
                             String avatar,
                             List<String> friends,
                             String accessToken,
                             String refreshToken) {
}

