package de.uniks.stp25.api.dto;

public record MoveV4Dto(String createdAt,
                        String _id,
                        String gameId,
                        String userId,
                        String action,
                        int roll,
                        String building,
                        RobberDto robber,
                        ResourceCountDto resources,
                        String partner,
                        String developmentCard
) {
}
