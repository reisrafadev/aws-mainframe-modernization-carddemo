package com.carddemo.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** COUSR00C - COUSR03C. */
class UserApiTest extends ApiTestSupport {

    @Test
    void listsTenUsersPerPage() throws Exception {
        mvc.perform(asAdmin(get("/api/users")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users[0].userId").value("ADMIN001"))
                .andExpect(jsonPath("$.users.length()").value(org.hamcrest.Matchers.lessThanOrEqualTo(10)));
    }

    @Test
    void regularUserCannotManageUsers() throws Exception {
        mvc.perform(asUser(get("/api/users"))).andExpect(status().isForbidden());
    }

    @Test
    void addUpdateAndDeleteUser() throws Exception {
        Map<String, String> user = Map.of("userId", "TEST0001", "firstName", "Grace", "lastName", "Hopper",
                "password", "cobol", "userType", "U");
        mvc.perform(withJson(asAdmin(post("/api/users")), user))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User TEST0001 has been added ..."));
        mvc.perform(withJson(asAdmin(post("/api/users")), user))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User ID already exist..."));

        mvc.perform(withJson(post("/api/auth/signon"), Map.of("userId", "test0001", "password", "COBOL")))
                .andExpect(status().isOk());

        mvc.perform(withJson(asAdmin(put("/api/users/TEST0001")), user))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Please modify to update ..."));
        mvc.perform(withJson(asAdmin(put("/api/users/TEST0001")),
                        Map.of("firstName", "Grace", "lastName", "Murray", "password", "cobol", "userType", "U")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User TEST0001 has been updated ..."));

        mvc.perform(asAdmin(delete("/api/users/TEST0001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User TEST0001 has been deleted ..."));
        mvc.perform(asAdmin(get("/api/users/TEST0001")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User ID NOT found..."));
    }

    @Test
    void addUserEdits() throws Exception {
        mvc.perform(withJson(asAdmin(post("/api/users")),
                        Map.of("userId", "X", "firstName", "", "lastName", "L", "password", "P", "userType", "U")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("First Name can NOT be empty..."))
                .andExpect(jsonPath("$.field").value("firstName"));
    }
}
