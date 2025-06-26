package de.uniks.stp25.api.dto;

public record AchievementDto(
        String createdAt,
        String updatedAt,
        String userId,
        String id,
        String unlockedAt,
        double progress
) {
}
