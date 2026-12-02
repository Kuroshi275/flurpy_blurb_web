package com.flurpyblurb.web;

import com.flurpyblurb.service.PlayerService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Об'єкти форм сайту з правилами валідації. */
public final class Forms {

    private Forms() {
    }

    public static class RegisterForm {
        @NotBlank(message = "Введіть нік")
        @Pattern(regexp = PlayerService.USERNAME_PATTERN, message = "3-20 символів: латиниця, цифри, _")
        private String username;

        @Email(message = "Некоректний email")
        @Size(max = 120)
        private String email;

        @NotBlank(message = "Введіть пароль")
        @Size(min = 6, max = 72, message = "Пароль: від 6 до 72 символів")
        private String password;

        private String confirmPassword;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    }

    public static class CommentForm {
        @NotBlank(message = "Коментар не може бути порожнім")
        @Size(max = 1000, message = "Максимум 1000 символів")
        private String text;

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

    public static class NewsForm {
        @NotBlank(message = "Введіть заголовок")
        @Size(max = 150, message = "Максимум 150 символів")
        private String title;

        @NotBlank(message = "Введіть текст")
        @Size(max = 5000, message = "Максимум 5000 символів")
        private String body;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }
    }

    public static class ProfileForm {
        @Size(max = 200, message = "Максимум 200 символів")
        private String bio;

        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
    }
}
