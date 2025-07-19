package de.uniks.stp25.api.dto;

public record MoveDto(String createdAt,
                      String _id,
                      String gameId,
                      String userId,
                      String action,
                      int roll,
                      String building,
                      RobberDto rob, //todo maybe needs to be changed to "rob"
                      ResourceCountDto resources,
                      String partner,
                      String developmentCard
) {
}
