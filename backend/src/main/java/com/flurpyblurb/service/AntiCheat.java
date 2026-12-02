package com.flurpyblurb.service;

import com.flurpyblurb.config.AppProperties;
import org.springframework.stereotype.Component;

/**
 * Перевірка правдоподібності результату (ЛР5).
 * У грі за одну трубу дається 1 очко, а труби з'являються не частіше ніж раз на секунду,
 * тому за durationMs мілісекунд неможливо набрати більше ніж ~durationMs/1000 очок.
 */
@Component
public class AntiCheat {

    private final AppProperties.Anticheat settings;

    public AntiCheat(AppProperties properties) {
        this.settings = properties.anticheat();
    }

    public boolean isEnabled() {
        return settings.enabled();
    }

    /** Максимально можливий рахунок за вказаний ігровий час. */
    public int maxPossiblePoints(long durationMs) {
        return (int) Math.floor(durationMs / 1000.0 * settings.maxPointsPerSecond()) + 3;
    }

    /** Повертає null, якщо все гаразд, або текст причини відхилення. */
    public String check(int points, long durationMs, long serverElapsedMs) {
        if (!settings.enabled()) {
            return null;
        }
        if (durationMs > serverElapsedMs + settings.toleranceMs()) {
            return "Тривалість гри більша, ніж минуло часу на сервері";
        }
        if (points > maxPossiblePoints(durationMs)) {
            return "Неможливий рахунок для такої тривалості гри";
        }
        return null;
    }
}
