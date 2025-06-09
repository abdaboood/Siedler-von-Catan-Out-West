package de.uniks.stp25.api.dto;

import java.util.List;

public record CreateGroupDto(
        String name,
        List<String> members
) {
}

