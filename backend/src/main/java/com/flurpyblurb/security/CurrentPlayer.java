package com.flurpyblurb.security;

import com.flurpyblurb.model.Player;
import com.flurpyblurb.repository.PlayerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

/**
 * Поточний гравець для будь-якого способу входу (форма, GitHub, JWT).
 * У всіх трьох випадках authentication.getName() == username гравця.
 */
@Component
public class CurrentPlayer {

    private final PlayerRepository players;

    public CurrentPlayer(PlayerRepository players) {
        this.players = players;
    }

    public Optional<Player> find() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return players.findByUsernameIgnoreCase(auth.getName());
    }

    /** Повертає гравця або кидає 401/403. */
    public Player require() {
        Player player = find().orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Потрібно увійти"));
        if (player.isBanned()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Акаунт заблоковано");
        }
        return player;
    }
}
