package com.flurpyblurb.model;

import jakarta.persistence.*;

import java.time.Instant;

/** Гравець (користувач сайту). */
@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String username;

    @Column(unique = true, length = 120)
    private String email;

    /** BCrypt-хеш. Для акаунтів GitHub може бути null. */
    @Column(length = 100)
    private String passwordHash;

    /** Ідентифікатор GitHub для входу через OAuth. */
    @Column(unique = true)
    private Long githubId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Role role = Role.USER;

    @Column(nullable = false)
    private boolean banned = false;

    @Column(length = 200)
    private String bio;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Player() {
    }

    public Player(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Long getGithubId() { return githubId; }
    public void setGithubId(Long githubId) { this.githubId = githubId; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isBanned() { return banned; }
    public void setBanned(boolean banned) { this.banned = banned; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public Instant getCreatedAt() { return createdAt; }
}
