package dev.carmej.sanrafael.core.entity;

import dev.carmej.sanrafael.core.constant.Condition;

import java.net.URL;
import java.util.List;

public record Product(
        String name,
        List<Report> reports,
        URL healthURL
) {
    public Condition calculateCurrentCondition() {
        if (reports == null || reports.isEmpty()) return Condition.CONDITION_ACTIVE;
        return reports.get(reports.size() - 1).calculateCondition();
    }

    public int calculateUptimePercentage() {
        if (reports == null || reports.isEmpty()) return 100;
        int active = 0;
        for (Report report : reports) {
            if (report.calculateCondition() == Condition.CONDITION_ACTIVE) {
                active++;
            }
        }
        return active * 100 / reports.size();
    }
}
