package com.flurpyblurb.service;

import com.flurpyblurb.model.Player;
import com.flurpyblurb.model.Role;
import com.flurpyblurb.repository.PlayerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class PlayerService {

    public static final String USERNAME_PATTERN = "^[A-Za-z0-9_]{3,20}$";

    private final PlayerRepository players;
    private final PasswordEncoder passwordEncoder;

    public PlayerService(PlayerRepository players, PasswordEncoder passwordEncoder) {
        this.players = players;
        this.passwordEncoder = passwordEncoder;
    }

    /** Реєстрація. Кидає 409, якщо нік або email зайняті. */
    @Transactional
    public Player register(String username, String email, String rawPassword) {
        if (players.existsByUsernameIgnoreCase(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Нік \"" + username + "\" вже зайнятий");
        }
        if (email != null && !email.isBlank() && players.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Цей email вже зареєстровано");
        }
        String normalizedEmail = (email == null || email.isBlank()) ? null : email.trim().toLowerCase();
        return players.save(new Player(username.trim(), normalizedEmail, passwordEncoder.encode(rawPassword)));
    }

    /** Перевірка логіну й пароля для API. Повертає порожньо, якщо дані невірні. */
    @Transactional(readOnly = true)
    public Optional<Player> checkCredentials(String username, String rawPassword) {
        return players.findByUsernameIgnoreCase(username)
                .filter(p -> p.getPasswordHash() != null)
                .filter(p -> passwordEncoder.matches(rawPassword, p.getPasswordHash()));
    }

    public Player getByUsername(String username) {
        return players.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Гравця не знайдено"));
    }

    @Transactional
    public void updateBio(Player player, String bio) {
        player.setBio(bio == null || bio.isBlank() ? null : bio.trim());
        players.save(player);
    }

    @Transactional
    public void setBanned(Long playerId, boolean banned) {
        Player player = players.findById(playerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Гравця не знайдено"));
        if (player.isAdmin() && banned) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Адміністратора заблокувати не можна");
        }
        player.setBanned(banned);
    }

    @Transactional
    public void setRole(Long playerId, Role role) {
        Player player = players.findById(playerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Гравця не знайдено"));
        player.setRole(role);
    }
}
