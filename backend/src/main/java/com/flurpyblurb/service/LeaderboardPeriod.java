package com.flurpyblurb.service;

import java.time.Duration;
import java.time.Instant;

/** Період для таблиці рекордів. */
public enum LeaderboardPeriod {
    DAY("За добу"),
    WEEK("За тиждень"),
    ALL("За весь час");

    private final String title;

    LeaderboardPeriod(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public Instant since() {
        return switch (this) {
            case DAY -> Instant.now().minus(Duration.ofDays(1));
            case WEEK -> Instant.now().minus(Duration.ofDays(7));
            case ALL -> Instant.EPOCH;
        };
    }

    /** Розбір параметра ?period=day|week|all (за замовчуванням - all). */
    public static LeaderboardPeriod parse(String value) {
        if (value == null || value.isBlank()) {
            return ALL;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ALL;
        }
    }
}
