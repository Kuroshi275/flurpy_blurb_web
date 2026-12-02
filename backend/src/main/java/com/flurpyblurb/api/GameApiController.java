package com.flurpyblurb.api;

import com.flurpyblurb.api.dto.ApiDtos.*;
import com.flurpyblurb.model.GameRun;
import com.flurpyblurb.model.Player;
import com.flurpyblurb.repository.LeaderboardRow;
import com.flurpyblurb.repository.PlayerRepository;
import com.flurpyblurb.repository.ScoreRepository;
import com.flurpyblurb.security.CurrentPlayer;
import com.flurpyblurb.service.LeaderboardPeriod;
import com.flurpyblurb.service.PlayerService;
import com.flurpyblurb.service.ScoreService;
import com.flurpyblurb.service.ScoreService.PlayerStats;
import com.flurpyblurb.service.ScoreService.SubmitResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Гра", description = "Забіги, рекорди, таблиця лідерів, профілі")
public class GameApiController {

    private final ScoreService scoreService;
    private final PlayerService playerService;
    private final CurrentPlayer currentPlayer;
    private final PlayerRepository players;
    private final ScoreRepository scores;

    public GameApiController(ScoreService scoreService, PlayerService playerService, CurrentPlayer currentPlayer,
                             PlayerRepository players, ScoreRepository scores) {
        this.scoreService = scoreService;
        this.playerService = playerService;
        this.currentPlayer = currentPlayer;
        this.players = players;
        this.scores = scores;
    }

    // ---------- Методи, що повертають дані ----------

    @GetMapping("/leaderboard")
    @Operation(summary = "Таблиця рекордів (найкращий результат кожного гравця)")
    public PageDto<LeaderboardEntry> leaderboard(
            @Parameter(description = "day | week | all") @RequestParam(defaultValue = "all") String period,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<LeaderboardRow> rows = scoreService.leaderboard(LeaderboardPeriod.parse(period), page, size);
        int offset = rows.getNumber() * rows.getSize();
        List<LeaderboardEntry> items = new ArrayList<>();
        for (int i = 0; i < rows.getContent().size(); i++) {
            LeaderboardRow row = rows.getContent().get(i);
            items.add(new LeaderboardEntry(offset + i + 1, row.username(), row.bestScore(), row.games()));
        }
        return new PageDto<>(items, rows.getNumber(), rows.getSize(), rows.getTotalElements(), rows.getTotalPages());
    }

    @GetMapping("/players/{username}")
    @Operation(summary = "Профіль гравця зі статистикою")
    public PlayerProfileDto player(@PathVariable String username) {
        return profileOf(playerService.getByUsername(username));
    }

    @GetMapping("/stats")
    @Operation(summary = "Загальна статистика гри")
    public StatsDto stats() {
        Page<LeaderboardRow> top = scoreService.leaderboard(LeaderboardPeriod.ALL, 0, 1);
        Integer topScore = top.isEmpty() ? null : top.getContent().get(0).bestScore();
        return new StatsDto(players.count(), scores.count(), topScore);
    }

    // ---------- Методи для авторизованих гравців ----------

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Мій профіль")
    public PlayerProfileDto me() {
        return profileOf(currentPlayer.require());
    }

    @PatchMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Оновити опис профілю")
    public PlayerProfileDto updateMe(@Valid @RequestBody UpdateProfileRequest request) {
        Player me = currentPlayer.require();
        playerService.updateBio(me, request.bio());
        return profileOf(me);
    }

    @PostMapping("/runs")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Почати забіг (викликається при першому помаху крил)")
    public RunStartResponse startRun() {
        GameRun run = scoreService.startRun(currentPlayer.require());
        return new RunStartResponse(run.getId(), run.getStartedAt());
    }

    @PostMapping("/scores")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Зберегти результат забігу",
            description = "Сервер перевіряє, що runId належить гравцю, і що рахунок можливий за таку тривалість (античит).")
    public SubmitScoreResponse submitScore(@Valid @RequestBody SubmitScoreRequest request) {
        SubmitResult result = scoreService.submit(currentPlayer.require(), request.runId(),
                request.score(), request.durationMs());
        return new SubmitScoreResponse(result.score().getId(), result.score().getPoints(),
                result.personalBest(), result.newPersonalBest(), result.rank());
    }

    @DeleteMapping("/scores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Видалити результат (лише адміністратор)")
    public void deleteScore(@PathVariable Long id) {
        scoreService.delete(id);
    }

    private PlayerProfileDto profileOf(Player player) {
        PlayerStats stats = scoreService.statsOf(player);
        return new PlayerProfileDto(PlayerDto.of(player), stats.bestScore(), stats.games(), stats.rank(),
                stats.recent().stream().map(ScoreDto::of).toList());
    }
}
