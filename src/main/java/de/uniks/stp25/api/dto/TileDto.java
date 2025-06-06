package de.uniks.stp25.api.dto;

public record TileDto(double x,
                      double y,
                      double z,
                      String type,
                      int numberToken) {
}
//TODO make sure type is specified by enum
//todo make sure