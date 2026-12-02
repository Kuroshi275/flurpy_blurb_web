package com.flurpyblurb.repository;

import com.flurpyblurb.model.Player;
import com.flurpyblurb.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByUsernameIgnoreCase(String username);

    Optional<Player> findByGithubId(Long githubId);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRole(Role role);

    Page<Player> findByUsernameContainingIgnoreCase(String part, Pageable pageable);
}
