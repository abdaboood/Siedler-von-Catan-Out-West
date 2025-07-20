package de.uniks.stp25.api.dto;

import java.util.List;

public record UpdateMapTemplateDto(String name,
                                   String icon,
                                   String description,
                                   List<TileTemplateDto> tiles,
                                   List<HarborTemplate> harbors) {
}
