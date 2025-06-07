package de.uniks.stp25.api.dto;

public record BuildingDto(double x,
                          double y,
                          double z,
                          String _id,
                          double side,
                          String type,
                          String gameId,
                          String owner) {
}
