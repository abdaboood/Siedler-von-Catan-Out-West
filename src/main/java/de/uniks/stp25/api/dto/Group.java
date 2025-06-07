package de.uniks.stp25.api.dto;

import java.util.List;

public record Group(
        String createdAt,
        String updatedAt,
        String _id,
        String name,
        List<String> members
        ) {
}

