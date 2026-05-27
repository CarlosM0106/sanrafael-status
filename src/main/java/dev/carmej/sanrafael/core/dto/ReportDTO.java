package dev.carmej.sanrafael.core.dto;

import dev.carmej.sanrafael.core.entity.Event;

import java.util.Date;
import java.util.List;

public record ReportDTO(
        Date date,
        List <Event> events,
        int ramUsagePercentage,
        int diskUsagePercentage
) {
}
