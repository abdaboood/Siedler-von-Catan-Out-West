package de.uniks.stp25.api.dto;

import java.util.List;

public record MapDto(String gameId,
                     List<TileDto> tiles,
                     List<HarborDto> harbors) {
}
