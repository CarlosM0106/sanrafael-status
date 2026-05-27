package dev.carmej.sanrafael.core.dto;

import dev.carmej.sanrafael.core.entity.Report;

public record HistoryEntryDTO(
        String productName,
        Report report
) {
}
