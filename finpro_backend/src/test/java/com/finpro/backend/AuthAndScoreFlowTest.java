package com.finpro.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class AuthAndScoreFlowTest {
    @Autowired
    private MockMvc mvc;

    private static String json(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    private String register(String username) throws Exception {
        String body = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(username, "rahasia123")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    void registerLoginAndSubmitScore() throws Exception {
        String token = register("kelvin");

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("kelvin", "rahasia123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        mvc.perform(post("/api/scores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"Kelvin FC\",\"goals\":7,\"assists\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.goals").value(7));

        mvc.perform(get("/api/scores/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].playerName").value("Kelvin FC"));

        mvc.perform(get("/api/scores/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assists").isNumber());
    }

    @Test
    void duplicateUsernameIsRejected() throws Exception {
        register("budi");
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("budi", "rahasia123")))
                .andExpect(status().isConflict());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        register("sari");
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("sari", "salahsalah")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void submitScoreWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(post("/api/scores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"X\",\"goals\":1,\"assists\":1}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void negativeGoalsAreRejected() throws Exception {
        String token = register("andi");
        mvc.perform(post("/api/scores")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"Andi\",\"goals\":-1,\"assists\":0}"))
                .andExpect(status().isBadRequest());
    }
}
