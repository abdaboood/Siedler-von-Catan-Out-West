package de.uniks.stp25.api.dto;

import java.util.List;

public record MapTemplateDto(String createdAt,
                             String updatedAt,
                             String _id,
                             String name,
                             String icon,
                             String description,
                             String createdBy,
                             double votes,
                             List<TileTemplateDto> tiles,
                             List<HarborTemplate> harbors) {
}
