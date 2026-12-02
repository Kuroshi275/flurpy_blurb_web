package com.flurpyblurb.service;

import com.flurpyblurb.model.Comment;
import com.flurpyblurb.model.NewsPost;
import com.flurpyblurb.model.Player;
import com.flurpyblurb.repository.CommentRepository;
import com.flurpyblurb.repository.NewsPostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NewsService {

    private final NewsPostRepository posts;
    private final CommentRepository comments;

    public NewsService(NewsPostRepository posts, CommentRepository comments) {
        this.posts = posts;
        this.comments = comments;
    }

    public Page<NewsPost> page(int page, int size) {
        return posts.findAllByOrderByPublishedAtDesc(PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)));
    }

    public List<NewsPost> latest() {
        return posts.findTop3ByOrderByPublishedAtDesc();
    }

    public NewsPost get(Long id) {
        return posts.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Новину не знайдено"));
    }

    public List<Comment> commentsOf(NewsPost post) {
        return comments.findByPostOrderByCreatedAtAsc(post);
    }

    @Transactional
    public NewsPost create(String title, String body, Player author) {
        return posts.save(new NewsPost(title.trim(), body.trim(), author));
    }

    @Transactional
    public NewsPost update(Long id, String title, String body) {
        NewsPost post = get(id);
        post.setTitle(title.trim());
        post.setBody(body.trim());
        return post;
    }

    @Transactional
    public void delete(Long id) {
        NewsPost post = get(id);
        comments.deleteByPost(post);
        posts.delete(post);
    }

    @Transactional
    public Comment addComment(Long postId, Player author, String text) {
        NewsPost post = get(postId);
        return comments.save(new Comment(post, author, text.trim()));
    }

    /** Видалити коментар може автор або адміністратор. Повертає id новини. */
    @Transactional
    public Long deleteComment(Long commentId, Player requester) {
        Comment comment = comments.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Коментар не знайдено"));
        boolean isAuthor = comment.getAuthor().getId().equals(requester.getId());
        if (!isAuthor && !requester.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Можна видаляти лише свої коментарі");
        }
        Long postId = comment.getPost().getId();
        comments.delete(comment);
        return postId;
    }
}
