package com.flurpyblurb;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Інтеграційні тести: застосунок стартує, сторінки відкриваються, API захищене. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "app.admin.password=admin-test-pass"
})
class FlurpyApplicationTests {

    @Autowired
    MockMvc mvc;

    @Test
    void homePageOpens() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void staticPagesOpen() throws Exception {
        mvc.perform(get("/about")).andExpect(status().isOk());
        mvc.perform(get("/leaderboard")).andExpect(status().isOk());
    }

    @Test
    void adminPageRequiresLogin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    void leaderboardApiIsPublic() throws Exception {
        mvc.perform(get("/api/leaderboard")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    void submittingScoreWithoutTokenIsRejected() throws Exception {
        mvc.perform(post("/api/scores").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerLoginAndPlayFlow() throws Exception {
        String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"tester\",\"password\":\"secret123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = body.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");

        String run = mvc.perform(post("/api/runs").header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String runId = run.replaceAll(".*\"runId\":\"([^\"]+)\".*", "$1");

        // Неможливий рахунок: 500 очок за 1 секунду - античит відхиляє
        mvc.perform(post("/api/scores").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"runId\":\"" + runId + "\",\"score\":500,\"durationMs\":1000}"))
                .andExpect(status().isUnprocessableEntity());
    }
}
