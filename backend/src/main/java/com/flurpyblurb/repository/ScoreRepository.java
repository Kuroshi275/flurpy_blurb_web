package com.flurpyblurb.repository;

import com.flurpyblurb.model.Player;
import com.flurpyblurb.model.Score;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    /** Таблиця рекордів: найкращий результат кожного гравця з моменту since. Забанені не показуються. */
    @Query(value = """
            select new com.flurpyblurb.repository.LeaderboardRow(p.username, max(s.points), count(s))
            from Score s join s.player p
            where s.createdAt >= :since and p.banned = false
            group by p.username
            order by max(s.points) desc, p.username asc
            """,
            countQuery = """
            select count(distinct s.player)
            from Score s
            where s.createdAt >= :since and s.player.banned = false
            """)
    Page<LeaderboardRow> leaderboard(@Param("since") Instant since, Pageable pageable);

    /** Скільки гравців мають рекорд кращий за points - для обчислення місця в рейтингу. */
    @Query("""
            select count(distinct s.player)
            from Score s
            where s.points > :points and s.player.banned = false
            """)
    long countPlayersWithBetterScore(@Param("points") int points);

    @Query("select max(s.points) from Score s where s.player = :player")
    Integer bestScoreOf(@Param("player") Player player);

    long countByPlayer(Player player);

    List<Score> findTop10ByPlayerOrderByCreatedAtDesc(Player player);

    @Query(value = "select s from Score s join fetch s.player order by s.createdAt desc",
            countQuery = "select count(s) from Score s")
    Page<Score> findRecentWithPlayer(Pageable pageable);
}
