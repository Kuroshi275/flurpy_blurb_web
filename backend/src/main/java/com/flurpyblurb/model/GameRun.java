package com.flurpyblurb.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Сесія забігу: створюється на початку гри, закривається при відправці результату.
 * Потрібна для античиту - сервер знає, коли гра реально почалась.
 */
@Entity
@Table(name = "game_runs")
public class GameRun {

    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id")
    private Player player;

    @Column(nullable = false)
    private Instant startedAt = Instant.now();

    @Column(nullable = false)
    private boolean finished = false;

    protected GameRun() {
    }

    public GameRun(Player player) {
        this.player = player;
    }

    public UUID getId() { return id; }
    public Player getPlayer() { return player; }
    public Instant getStartedAt() { return startedAt; }
    public boolean isFinished() { return finished; }
    public void setFinished(boolean finished) { this.finished = finished; }
}
