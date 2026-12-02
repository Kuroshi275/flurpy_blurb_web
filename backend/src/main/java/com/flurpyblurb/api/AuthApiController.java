package com.flurpyblurb.api;

import com.flurpyblurb.api.dto.ApiDtos.*;
import com.flurpyblurb.model.Player;
import com.flurpyblurb.security.JwtService;
import com.flurpyblurb.service.PlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Авторизація", description = "Реєстрація та отримання JWT-токена")
public class AuthApiController {

    private final PlayerService playerService;
    private final JwtService jwtService;

    public AuthApiController(PlayerService playerService, JwtService jwtService) {
        this.playerService = playerService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Зареєструвати гравця і одразу отримати токен")
    public TokenResponse register(@Valid @RequestBody RegisterRequest request) {
        Player player = playerService.register(request.username(), request.email(), request.password());
        return tokenFor(player);
    }

    @PostMapping("/login")
    @Operation(summary = "Увійти за ніком і паролем")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        Player player = playerService.checkCredentials(request.username(), request.password())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Невірний нік або пароль"));
        if (player.isBanned()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Акаунт заблоковано");
        }
        return tokenFor(player);
    }

    private TokenResponse tokenFor(Player player) {
        return new TokenResponse(jwtService.issueToken(player), "Bearer", jwtService.ttlSeconds(), PlayerDto.of(player));
    }
}
