package com.flurpyblurb.api;

import com.flurpyblurb.api.dto.ApiDtos;
import com.flurpyblurb.api.dto.ApiDtos.*;
import com.flurpyblurb.model.NewsPost;
import com.flurpyblurb.repository.CommentRepository;
import com.flurpyblurb.security.CurrentPlayer;
import com.flurpyblurb.service.NewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@Tag(name = "Новини", description = "Новини гри та коментарі")
public class NewsApiController {

    private final NewsService newsService;
    private final CommentRepository comments;
    private final CurrentPlayer currentPlayer;

    public NewsApiController(NewsService newsService, CommentRepository comments, CurrentPlayer currentPlayer) {
        this.newsService = newsService;
        this.comments = comments;
        this.currentPlayer = currentPlayer;
    }

    @GetMapping
    @Operation(summary = "Список новин")
    public PageDto<NewsDto> list(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size) {
        Page<NewsPost> posts = newsService.page(page, size);
        List<NewsDto> items = posts.getContent().stream()
                .map(p -> ApiDtos.newsOf(p, comments.countByPost(p)))
                .toList();
        return new PageDto<>(items, posts.getNumber(), posts.getSize(), posts.getTotalElements(), posts.getTotalPages());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Одна новина")
    public NewsDto get(@PathVariable Long id) {
        NewsPost post = newsService.get(id);
        return ApiDtos.newsOf(post, comments.countByPost(post));
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "Коментарі до новини")
    public List<CommentDto> commentsOf(@PathVariable Long id) {
        return newsService.commentsOf(newsService.get(id)).stream().map(CommentDto::of).toList();
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Додати коментар")
    public CommentDto addComment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        return CommentDto.of(newsService.addComment(id, currentPlayer.require(), request.text()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Створити новину (адміністратор)")
    public NewsDto create(@Valid @RequestBody NewsRequest request) {
        return ApiDtos.newsOf(newsService.create(request.title(), request.body(), currentPlayer.require()), 0);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Редагувати новину (адміністратор)")
    public NewsDto update(@PathVariable Long id, @Valid @RequestBody NewsRequest request) {
        NewsPost post = newsService.update(id, request.title(), request.body());
        return ApiDtos.newsOf(post, comments.countByPost(post));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Видалити новину (адміністратор)")
    public void delete(@PathVariable Long id) {
        newsService.delete(id);
    }
}
