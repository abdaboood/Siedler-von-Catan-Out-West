package de.uniks.stp25.api.dto;

public record AchievementSummaryDto(String id,
                                    double started,
                                    double unlocked,
                                    double progress) {
}
