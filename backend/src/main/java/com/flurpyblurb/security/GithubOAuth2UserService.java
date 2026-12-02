package com.flurpyblurb.security;

import com.flurpyblurb.model.Player;
import com.flurpyblurb.repository.PlayerRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Вхід через GitHub: знаходить гравця за githubId або створює нового.
 * Повертає користувача, у якого getName() == username гравця на нашому сайті.
 */
@Service
public class GithubOAuth2UserService extends DefaultOAuth2UserService {

    public static final String USERNAME_ATTRIBUTE = "flurpyUsername";

    private final PlayerRepository players;

    public GithubOAuth2UserService(PlayerRepository players) {
        this.players = players;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User githubUser = super.loadUser(userRequest);

        Number idAttribute = githubUser.getAttribute("id");
        String login = githubUser.getAttribute("login");
        if (idAttribute == null || login == null) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_user"), "GitHub не повернув дані користувача");
        }
        long githubId = idAttribute.longValue();

        Player player = players.findByGithubId(githubId).orElseGet(() -> {
            Player created = new Player(uniqueUsername(login), null, null);
            created.setGithubId(githubId);
            return players.save(created);
        });

        if (player.isBanned()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("banned"), "Акаунт заблоковано адміністратором");
        }

        Map<String, Object> attributes = new HashMap<>(githubUser.getAttributes());
        attributes.put(USERNAME_ATTRIBUTE, player.getUsername());

        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_" + player.getRole().name())),
                attributes,
                USERNAME_ATTRIBUTE);
    }

    /** Нік GitHub може бути зайнятий на нашому сайті - тоді додаємо номер. */
    private String uniqueUsername(String githubLogin) {
        String base = githubLogin.replaceAll("[^A-Za-z0-9_]", "_");
        if (base.length() > 24) {
            base = base.substring(0, 24);
        }
        if (base.length() < 3) {
            base = "gh_" + base;
        }
        String candidate = base;
        int suffix = 1;
        while (players.existsByUsernameIgnoreCase(candidate)) {
            candidate = base + "_" + suffix++;
        }
        return candidate;
    }
}
