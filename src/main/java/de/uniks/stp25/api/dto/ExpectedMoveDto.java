package de.uniks.stp25.api.dto;

import java.util.List;

public record ExpectedMoveDto(String action,
                              List<String> players) {
}
