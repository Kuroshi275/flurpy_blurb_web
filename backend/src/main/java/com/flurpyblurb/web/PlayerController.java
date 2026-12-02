package com.flurpyblurb.web;

import com.flurpyblurb.model.Player;
import com.flurpyblurb.security.CurrentPlayer;
import com.flurpyblurb.service.PlayerService;
import com.flurpyblurb.service.ScoreService;
import com.flurpyblurb.web.Forms.ProfileForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/** Профілі гравців і редагування власного профілю. */
@Controller
public class PlayerController {

    private final PlayerService playerService;
    private final ScoreService scoreService;
    private final CurrentPlayer currentPlayer;

    public PlayerController(PlayerService playerService, ScoreService scoreService, CurrentPlayer currentPlayer) {
        this.playerService = playerService;
        this.scoreService = scoreService;
        this.currentPlayer = currentPlayer;
    }

    @GetMapping("/players/{username}")
    public String profile(@PathVariable String username, Model model) {
        Player player = playerService.getByUsername(username);
        model.addAttribute("player", player);
        model.addAttribute("stats", scoreService.statsOf(player));
        model.addAttribute("isMe", currentPlayer.find().map(p -> p.getId().equals(player.getId())).orElse(false));
        return "players/profile";
    }

    @GetMapping("/profile")
    public String myProfile() {
        return "redirect:/players/" + currentPlayer.require().getUsername();
    }

    @GetMapping("/profile/edit")
    public String editForm(Model model) {
        ProfileForm form = new ProfileForm();
        form.setBio(currentPlayer.require().getBio());
        model.addAttribute("form", form);
        return "players/edit";
    }

    @PostMapping("/profile/edit")
    public String edit(@Valid @ModelAttribute("form") ProfileForm form, BindingResult errors) {
        if (errors.hasErrors()) {
            return "players/edit";
        }
        Player me = currentPlayer.require();
        playerService.updateBio(me, form.getBio());
        return "redirect:/players/" + me.getUsername() + "?saved";
    }
}
