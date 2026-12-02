package com.flurpyblurb.web;

import com.flurpyblurb.model.NewsPost;
import com.flurpyblurb.security.CurrentPlayer;
import com.flurpyblurb.service.NewsService;
import com.flurpyblurb.web.Forms.CommentForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/** Новини та коментарі (дії зареєстрованих користувачів, що зберігаються на сервері). */
@Controller
public class NewsController {

    private final NewsService newsService;
    private final CurrentPlayer currentPlayer;

    public NewsController(NewsService newsService, CurrentPlayer currentPlayer) {
        this.newsService = newsService;
        this.currentPlayer = currentPlayer;
    }

    @GetMapping("/news")
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("posts", newsService.page(page, 10));
        return "news/list";
    }

    @GetMapping("/news/{id}")
    public String view(@PathVariable Long id, Model model) {
        fillPostModel(id, model);
        model.addAttribute("commentForm", new CommentForm());
        return "news/view";
    }

    @PostMapping("/news/{id}/comments")
    public String addComment(@PathVariable Long id,
                             @Valid @ModelAttribute("commentForm") CommentForm form,
                             BindingResult errors,
                             Model model) {
        if (errors.hasErrors()) {
            fillPostModel(id, model);
            return "news/view";
        }
        newsService.addComment(id, currentPlayer.require(), form.getText());
        return "redirect:/news/" + id + "#comments";
    }

    @PostMapping("/comments/{commentId}/delete")
    public String deleteComment(@PathVariable Long commentId) {
        Long postId = newsService.deleteComment(commentId, currentPlayer.require());
        return "redirect:/news/" + postId + "#comments";
    }

    private void fillPostModel(Long id, Model model) {
        NewsPost post = newsService.get(id);
        model.addAttribute("post", post);
        model.addAttribute("comments", newsService.commentsOf(post));
        model.addAttribute("me", currentPlayer.find().orElse(null));
    }
}
