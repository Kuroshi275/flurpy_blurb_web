package com.flurpyblurb.web;

import com.flurpyblurb.repository.LeaderboardRow;
import com.flurpyblurb.service.LeaderboardPeriod;
import com.flurpyblurb.service.ScoreService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LeaderboardController {

    private static final int PAGE_SIZE = 20;

    private final ScoreService scoreService;

    public LeaderboardController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @GetMapping("/leaderboard")
    public String leaderboard(@RequestParam(defaultValue = "all") String period,
                              @RequestParam(defaultValue = "0") int page,
                              Model model) {
        LeaderboardPeriod selected = LeaderboardPeriod.parse(period);
        Page<LeaderboardRow> rows = scoreService.leaderboard(selected, page, PAGE_SIZE);
        model.addAttribute("rows", rows);
        model.addAttribute("period", selected);
        model.addAttribute("periods", LeaderboardPeriod.values());
        model.addAttribute("rankOffset", rows.getNumber() * PAGE_SIZE);
        return "leaderboard";
    }
}
