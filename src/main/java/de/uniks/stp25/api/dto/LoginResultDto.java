package de.uniks.stp25.api.dto;

import java.util.List;

public record LoginResultDto(String createdAt,
                             String updatedAt,
                             String _id,
                             String name,
                             String status,
                             String avatar,
                             List<String> friends, // TODO karim: can this be deleted? should not be here according to swagger
                             String accessToken,
                             String refreshToken) {
}
