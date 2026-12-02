package com.flurpyblurb.repository;

/** Рядок таблиці рекордів: найкращий результат гравця за період. */
public record LeaderboardRow(String username, Integer bestScore, Long games) {
}
