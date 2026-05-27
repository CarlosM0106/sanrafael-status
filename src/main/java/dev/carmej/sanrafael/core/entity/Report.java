package dev.carmej.sanrafael.core.entity;

import dev.carmej.sanrafael.core.constant.Condition;

import java.util.Date;
import java.util.List;

public record Report(
        String id,
        Date date,
        List<Event> events,
        int ramUsagePercentage,
        int diskUsagePercentage
) {
    public Condition calculateCondition() {
        if (isAnyEventWithCondition(Condition.CONDITION_ERROR)) {
            return Condition.CONDITION_ERROR;
        }
        if (isAnyEventWithCondition(Condition.CONDITION_WARNING)) {
            return Condition.CONDITION_WARNING;
        }

        return Condition.CONDITION_ACTIVE;
    }

    private boolean isAnyEventWithCondition(Condition condition) {
        for (Event event : events) {
            if (condition.equals(event.condition())) {
                return true;
            }
        }
        return false;
    }

}
