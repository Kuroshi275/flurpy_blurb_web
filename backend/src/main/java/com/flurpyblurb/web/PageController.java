package com.flurpyblurb.web;

import com.flurpyblurb.service.LeaderboardPeriod;
import com.flurpyblurb.service.NewsService;
import com.flurpyblurb.service.ScoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Головна та статичні сторінки. */
@Controller
public class PageController {

    private final ScoreService scoreService;
    private final NewsService newsService;

    public PageController(ScoreService scoreService, NewsService newsService) {
        this.scoreService = scoreService;
        this.newsService = newsService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("topToday", scoreService.leaderboard(LeaderboardPeriod.DAY, 0, 5).getContent());
        model.addAttribute("topAll", scoreService.leaderboard(LeaderboardPeriod.ALL, 0, 5).getContent());
        model.addAttribute("latestNews", newsService.latest());
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/how-to-play")
    public String howToPlay() {
        return "how-to-play";
    }
}
