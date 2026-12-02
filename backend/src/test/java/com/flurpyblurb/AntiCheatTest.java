package com.flurpyblurb;

import com.flurpyblurb.config.AppProperties;
import com.flurpyblurb.service.AntiCheat;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AntiCheatTest {

    private final AntiCheat antiCheat = new AntiCheat(new AppProperties(
            null, null, false, null, null,
            new AppProperties.Anticheat(true, 1.0, 2000)));

    @Test
    void realisticScoreIsAccepted() {
        // 20 очок за 60 секунд гри, на сервері минуло 65 секунд
        assertNull(antiCheat.check(20, 60_000, 65_000));
    }

    @Test
    void tooHighScoreIsRejected() {
        assertNotNull(antiCheat.check(500, 10_000, 12_000));
    }

    @Test
    void durationLongerThanServerTimeIsRejected() {
        // Клієнт каже, що грав 10 хвилин, а забіг почався 5 секунд тому
        assertNotNull(antiCheat.check(5, 600_000, 5_000));
    }
}
