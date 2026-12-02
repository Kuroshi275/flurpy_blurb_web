package com.flurpyblurb.security;

import com.flurpyblurb.model.Player;
import com.flurpyblurb.repository.PlayerRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Завантаження гравця для входу через форму логіну на сайті. */
@Service
public class PlayerUserDetailsService implements UserDetailsService {

    private final PlayerRepository players;

    public PlayerUserDetailsService(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Player player = players.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Гравця не знайдено"));

        if (player.getPasswordHash() == null) {
            // Акаунт створено через GitHub - пароля немає
            throw new UsernameNotFoundException("Для цього акаунта використовуйте вхід через GitHub");
        }

        return User.withUsername(player.getUsername())
                .password(player.getPasswordHash())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + player.getRole().name())))
                .accountLocked(player.isBanned())
                .build();
    }
}
