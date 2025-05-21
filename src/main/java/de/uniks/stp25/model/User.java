package de.uniks.stp25.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record User(
        String createdAt,
        String updatedAt,
        String _id,
        String name,
        String status,
        String avatar

){

}
