package com.flurpyblurb.service;

import com.flurpyblurb.model.GameRun;
import com.flurpyblurb.model.Player;
import com.flurpyblurb.model.Score;
import com.flurpyblurb.repository.GameRunRepository;
import com.flurpyblurb.repository.LeaderboardRow;
import com.flurpyblurb.repository.ScoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ScoreService {

    private static final Logger log = LoggerFactory.getLogger(ScoreService.class);

    private final ScoreRepository scores;
    private final GameRunRepository runs;
    private final AntiCheat antiCheat;

    public ScoreService(ScoreRepository scores, GameRunRepository runs, AntiCheat antiCheat) {
        this.scores = scores;
        this.runs = runs;
        this.antiCheat = antiCheat;
    }

    /** Результат збереження рекорду. */
    public record SubmitResult(Score score, int rank, int personalBest, boolean newPersonalBest) {
    }

    /** Статистика гравця для профілю. */
    public record PlayerStats(int bestScore, long games, int rank, List<Score> recent) {
    }

    @Transactional
    public GameRun startRun(Player player) {
        return runs.save(new GameRun(player));
    }

    // noRollbackFor: якщо античит відхилив результат, забіг все одно позначається завершеним
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public SubmitResult submit(Player player, UUID runId, int points, long durationMs) {
        GameRun run = runs.findById(runId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Невідомий забіг (runId)"));
        if (!run.getPlayer().getId().equals(player.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Це забіг іншого гравця");
        }
        if (run.isFinished()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Результат цього забігу вже збережено");
        }

        long serverElapsedMs = Duration.between(run.getStartedAt(), Instant.now()).toMillis();
        String problem = antiCheat.check(points, durationMs, serverElapsedMs);
        if (problem != null) {
            log.warn("Anti-cheat rejected score: player={}, points={}, durationMs={}, serverElapsedMs={}, reason={}",
                    player.getUsername(), points, durationMs, serverElapsedMs, problem);
            run.setFinished(true);
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, problem);
        }

        Integer previousBest = scores.bestScoreOf(player);
        Score saved = scores.save(new Score(player, points, durationMs));
        run.setFinished(true);

        int best = Math.max(previousBest == null ? 0 : previousBest, points);
        boolean newBest = previousBest == null || points > previousBest;
        int rank = (int) scores.countPlayersWithBetterScore(best) + 1;
        return new SubmitResult(saved, rank, best, newBest);
    }

    @Transactional(readOnly = true)
    public Page<LeaderboardRow> leaderboard(LeaderboardPeriod period, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return scores.leaderboard(period.since(), PageRequest.of(Math.max(page, 0), safeSize));
    }

    @Transactional(readOnly = true)
    public PlayerStats statsOf(Player player) {
        Integer best = scores.bestScoreOf(player);
        int bestScore = best == null ? 0 : best;
        long games = scores.countByPlayer(player);
        int rank = games == 0 ? 0 : (int) scores.countPlayersWithBetterScore(bestScore) + 1;
        return new PlayerStats(bestScore, games, rank, scores.findTop10ByPlayerOrderByCreatedAtDesc(player));
    }

    @Transactional
    public void delete(Long scoreId) {
        if (!scores.existsById(scoreId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Результат не знайдено");
        }
        scores.deleteById(scoreId);
    }
}
