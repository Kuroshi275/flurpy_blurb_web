package com.flurpyblurb.model;

import jakarta.persistence.*;

import java.time.Instant;

/** Новина / патч-ноут, які публікує адміністратор. */
@Entity
@Table(name = "news_posts")
public class NewsPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 5000)
    private String body;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private Player author;

    @Column(nullable = false)
    private Instant publishedAt = Instant.now();

    protected NewsPost() {
    }

    public NewsPost(String title, String body, Player author) {
        this.title = title;
        this.body = body;
        this.author = author;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public Player getAuthor() { return author; }
    public Instant getPublishedAt() { return publishedAt; }
}
