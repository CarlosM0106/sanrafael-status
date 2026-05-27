package dev.carmej.sanrafael.core.entity;

import dev.carmej.sanrafael.core.constant.Condition;

public record Event(
        String id,
        Condition condition,
        String description
) {
}
