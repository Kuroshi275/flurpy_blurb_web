package com.flurpyblurb.model;

import jakarta.persistence.*;

import java.time.Instant;

/** Результат одного забігу. */
@Entity
@Table(name = "scores", indexes = {
        @Index(name = "idx_scores_points", columnList = "points"),
        @Index(name = "idx_scores_created", columnList = "created_at")
})
public class Score {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id")
    private Player player;

    /** Кількість пройдених труб. */
    @Column(nullable = false)
    private int points;

    /** Тривалість забігу в ігровому часі, мс. */
    @Column(nullable = false)
    private long durationMs;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Score() {
    }

    public Score(Player player, int points, long durationMs) {
        this.player = player;
        this.points = points;
        this.durationMs = durationMs;
    }

    public Long getId() { return id; }
    public Player getPlayer() { return player; }
    public int getPoints() { return points; }
    public long getDurationMs() { return durationMs; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
