package com.flurpyblurb.web.admin;

import com.flurpyblurb.model.NewsPost;
import com.flurpyblurb.model.Role;
import com.flurpyblurb.repository.CommentRepository;
import com.flurpyblurb.repository.NewsPostRepository;
import com.flurpyblurb.repository.PlayerRepository;
import com.flurpyblurb.repository.ScoreRepository;
import com.flurpyblurb.security.CurrentPlayer;
import com.flurpyblurb.service.NewsService;
import com.flurpyblurb.service.PlayerService;
import com.flurpyblurb.service.ScoreService;
import com.flurpyblurb.web.Forms.NewsForm;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

/** Адмін-панель: новини, гравці (бан, ролі), модерація рекордів. Доступ лише для ROLE_ADMIN. */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final PlayerRepository players;
    private final ScoreRepository scores;
    private final NewsPostRepository newsPosts;
    private final CommentRepository comments;
    private final PlayerService playerService;
    private final ScoreService scoreService;
    private final NewsService newsService;
    private final CurrentPlayer currentPlayer;

    public AdminController(PlayerRepository players, ScoreRepository scores, NewsPostRepository newsPosts,
                           CommentRepository comments, PlayerService playerService, ScoreService scoreService,
                           NewsService newsService, CurrentPlayer currentPlayer) {
        this.players = players;
        this.scores = scores;
        this.newsPosts = newsPosts;
        this.comments = comments;
        this.playerService = playerService;
        this.scoreService = scoreService;
        this.newsService = newsService;
        this.currentPlayer = currentPlayer;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("playerCount", players.count());
        model.addAttribute("scoreCount", scores.count());
        model.addAttribute("newsCount", newsPosts.count());
        model.addAttribute("commentCount", comments.count());
        return "admin/dashboard";
    }

    // ---------- Новини ----------

    @GetMapping("/news")
    public String news(Model model) {
        model.addAttribute("posts", newsPosts.findAll(Sort.by(Sort.Direction.DESC, "publishedAt")));
        return "admin/news";
    }

    @GetMapping("/news/new")
    public String newPostForm(Model model) {
        model.addAttribute("form", new NewsForm());
        model.addAttribute("postId", null);
        return "admin/news-form";
    }

    @PostMapping("/news/new")
    public String createPost(@Valid @ModelAttribute("form") NewsForm form, BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("postId", null);
            return "admin/news-form";
        }
        NewsPost post = newsService.create(form.getTitle(), form.getBody(), currentPlayer.require());
        return "redirect:/news/" + post.getId();
    }

    @GetMapping("/news/{id}/edit")
    public String editPostForm(@PathVariable Long id, Model model) {
        NewsPost post = newsService.get(id);
        NewsForm form = new NewsForm();
        form.setTitle(post.getTitle());
        form.setBody(post.getBody());
        model.addAttribute("form", form);
        model.addAttribute("postId", id);
        return "admin/news-form";
    }

    @PostMapping("/news/{id}/edit")
    public String updatePost(@PathVariable Long id, @Valid @ModelAttribute("form") NewsForm form,
                             BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("postId", id);
            return "admin/news-form";
        }
        newsService.update(id, form.getTitle(), form.getBody());
        return "redirect:/news/" + id;
    }

    @PostMapping("/news/{id}/delete")
    public String deletePost(@PathVariable Long id, RedirectAttributes flash) {
        newsService.delete(id);
        flash.addFlashAttribute("message", "Новину видалено");
        return "redirect:/admin/news";
    }

    // ---------- Гравці ----------

    @GetMapping("/players")
    public String players(@RequestParam(defaultValue = "") String q,
                          @RequestParam(defaultValue = "0") int page,
                          Model model) {
        model.addAttribute("q", q);
        model.addAttribute("players", players.findByUsernameContainingIgnoreCase(q,
                PageRequest.of(Math.max(page, 0), 30, Sort.by("createdAt").descending())));
        return "admin/players";
    }

    @PostMapping("/players/{id}/ban")
    public String ban(@PathVariable Long id, @RequestParam boolean banned, RedirectAttributes flash) {
        try {
            playerService.setBanned(id, banned);
            flash.addFlashAttribute("message", banned ? "Гравця заблоковано" : "Гравця розблоковано");
        } catch (ResponseStatusException e) {
            flash.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/admin/players";
    }

    @PostMapping("/players/{id}/role")
    public String role(@PathVariable Long id, @RequestParam Role role, RedirectAttributes flash) {
        if (currentPlayer.require().getId().equals(id)) {
            flash.addFlashAttribute("error", "Не можна змінити роль самому собі");
            return "redirect:/admin/players";
        }
        playerService.setRole(id, role);
        flash.addFlashAttribute("message", "Роль змінено на " + role);
        return "redirect:/admin/players";
    }

    // ---------- Рекорди ----------

    @GetMapping("/scores")
    public String scores(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("scores", scores.findRecentWithPlayer(PageRequest.of(Math.max(page, 0), 50)));
        return "admin/scores";
    }

    @PostMapping("/scores/{id}/delete")
    public String deleteScore(@PathVariable Long id, RedirectAttributes flash) {
        scoreService.delete(id);
        flash.addFlashAttribute("message", "Результат видалено");
        return "redirect:/admin/scores";
    }
}
