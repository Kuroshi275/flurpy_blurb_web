package com.flurpyblurb.config;

import com.flurpyblurb.model.Player;
import com.flurpyblurb.model.Role;
import com.flurpyblurb.model.Score;
import com.flurpyblurb.repository.NewsPostRepository;
import com.flurpyblurb.repository.PlayerRepository;
import com.flurpyblurb.repository.ScoreRepository;
import com.flurpyblurb.model.NewsPost;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Random;

/** Початкові дані: адміністратор, перша новина і (опційно) демо-гравці з рекордами. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PlayerRepository players;
    private final ScoreRepository scores;
    private final NewsPostRepository news;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;

    public DataInitializer(PlayerRepository players, ScoreRepository scores, NewsPostRepository news,
                           PasswordEncoder passwordEncoder, AppProperties properties) {
        this.players = players;
        this.scores = scores;
        this.news = news;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Player admin = createAdminIfMissing();

        if (news.count() == 0) {
            news.save(new NewsPost(
                    "Flurpy Blurb тепер у браузері!",
                    "Гра переїхала у веб. Реєструйся, лови рекорди і потрапляй у таблицю лідерів.\n"
                            + "Пиши в коментарях, що додати в наступному оновленні.",
                    admin));
        }

        if (properties.seedDemo() && scores.count() == 0) {
            seedDemoPlayers();
        }
    }

    private Player createAdminIfMissing() {
        String username = properties.admin().username();
        return players.findByUsernameIgnoreCase(username).orElseGet(() -> {
            String password = properties.admin().password();
            boolean generated = password == null || password.isBlank();
            if (generated) {
                password = randomPassword();
            }
            Player admin = new Player(username, null, passwordEncoder.encode(password));
            admin.setRole(Role.ADMIN);
            players.save(admin);
            if (generated) {
                log.warn("=== Створено адміністратора '{}' з паролем: {} (задайте ADMIN_PASSWORD, щоб обрати свій) ===",
                        username, password);
            } else {
                log.info("Створено адміністратора '{}'", username);
            }
            return admin;
        });
    }

    private void seedDemoPlayers() {
        String[] names = {"blurb_master", "sky_hopper", "pipe_dodger", "rocket_bird", "cloud_runner", "flappy_fan"};
        Random random = new Random(42);
        for (String name : names) {
            if (players.existsByUsernameIgnoreCase(name)) {
                continue;
            }
            // Демо-акаунти з випадковим паролем: увійти в них не можна, вони лише для таблиці
            Player player = players.save(new Player(name, null, passwordEncoder.encode(randomPassword())));
            int games = 3 + random.nextInt(6);
            for (int i = 0; i < games; i++) {
                int points = random.nextInt(40);
                long durationMs = (points * 4L + 3) * 1000;
                Score score = new Score(player, points, durationMs);
                score.setCreatedAt(Instant.now().minus(Duration.ofHours(random.nextInt(24 * 14))));
                scores.save(score);
            }
        }
        log.info("Додано демо-гравців для таблиці рекордів (SEED_DEMO=false, щоб вимкнути)");
    }

    private static String randomPassword() {
        byte[] bytes = new byte[12];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
