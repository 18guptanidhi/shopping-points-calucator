package com.shopping.points.model;

import java.util.Map;

public class Points {
    private long customerId;
    private long totalPoints;

    private Map<String, Long> lastMonthsPoints;

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(long totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Map<String, Long> getLastMonthsPoints() {
        return lastMonthsPoints;
    }

    public void setLastMonthsPoints(Map<String, Long> lastMonthsPoints) {
        this.lastMonthsPoints = lastMonthsPoints;
    }
}
