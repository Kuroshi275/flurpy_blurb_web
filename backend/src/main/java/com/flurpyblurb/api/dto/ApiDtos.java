package com.flurpyblurb.api.dto;

import com.flurpyblurb.model.Comment;
import com.flurpyblurb.model.NewsPost;
import com.flurpyblurb.model.Player;
import com.flurpyblurb.model.Score;
import com.flurpyblurb.service.PlayerService;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Об'єкти запитів і відповідей REST API.
 * Сутності БД назовні не віддаються - лише ці записи (records).
 */
public final class ApiDtos {

    private ApiDtos() {
    }

    // ---------- Авторизація ----------

    public record RegisterRequest(
            @NotBlank @Pattern(regexp = PlayerService.USERNAME_PATTERN, message = "3-20 символів: латиниця, цифри, _")
            String username,
            @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 6, max = 72) String password) {
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record TokenResponse(String token, String tokenType, long expiresIn, PlayerDto player) {
    }

    // ---------- Гравці ----------

    public record PlayerDto(String username, String role, String bio, Instant createdAt) {
        public static PlayerDto of(Player p) {
            return new PlayerDto(p.getUsername(), p.getRole().name(), p.getBio(), p.getCreatedAt());
        }
    }

    public record PlayerProfileDto(PlayerDto player, int bestScore, long games, int rank, List<ScoreDto> recent) {
    }

    public record UpdateProfileRequest(@Size(max = 200) String bio) {
    }

    // ---------- Рекорди ----------

    public record RunStartResponse(UUID runId, Instant startedAt) {
    }

    public record SubmitScoreRequest(
            @NotNull UUID runId,
            @Min(0) @Max(100000) int score,
            @Min(0) @Max(24L * 3600 * 1000) long durationMs) {
    }

    public record SubmitScoreResponse(long scoreId, int score, int personalBest, boolean newPersonalBest, int rank) {
    }

    public record ScoreDto(long id, String username, int score, long durationMs, Instant createdAt) {
        public static ScoreDto of(Score s) {
            return new ScoreDto(s.getId(), s.getPlayer().getUsername(), s.getPoints(), s.getDurationMs(), s.getCreatedAt());
        }
    }

    public record LeaderboardEntry(int rank, String username, int bestScore, long games) {
    }

    public record PageDto<T>(List<T> items, int page, int size, long totalItems, int totalPages) {
    }

    @Schema(description = "Загальна статистика гри")
    public record StatsDto(long players, long scores, Integer topScore) {
    }

    // ---------- Новини ----------

    public record NewsDto(long id, String title, String body, String author, Instant publishedAt, long comments) {
    }

    public record NewsRequest(@NotBlank @Size(max = 150) String title, @NotBlank @Size(max = 5000) String body) {
    }

    public record CommentDto(long id, String author, String text, Instant createdAt) {
        public static CommentDto of(Comment c) {
            return new CommentDto(c.getId(), c.getAuthor().getUsername(), c.getText(), c.getCreatedAt());
        }
    }

    public record CommentRequest(@NotBlank @Size(max = 1000) String text) {
    }

    public static NewsDto newsOf(NewsPost post, long commentCount) {
        return new NewsDto(post.getId(), post.getTitle(), post.getBody(),
                post.getAuthor() == null ? null : post.getAuthor().getUsername(),
                post.getPublishedAt(), commentCount);
    }
}
