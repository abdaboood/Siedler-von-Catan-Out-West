package de.uniks.stp25.api.dto;

import java.util.List;

public record UpdateGroupDto(
        String name,
        List<String> members
) {
}

