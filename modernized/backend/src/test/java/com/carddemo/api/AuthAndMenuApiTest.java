package com.carddemo.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** COSGN00C / COMEN01C / COADM01C. */
class AuthAndMenuApiTest extends ApiTestSupport {

    @Test
    void adminSignonRoutesToAdminMenu() throws Exception {
        mvc.perform(withJson(post("/api/auth/signon"), Map.of("userId", "admin001", "password", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userType").value("A"))
                .andExpect(jsonPath("$.nextProgram").value("COADM01C"))
                .andExpect(jsonPath("$.nextTransaction").value("CA00"));
    }

    @Test
    void regularSignonRoutesToMainMenu() throws Exception {
        mvc.perform(withJson(post("/api/auth/signon"), Map.of("userId", "USER0001", "password", "PASSWORD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextProgram").value("COMEN01C"))
                .andExpect(jsonPath("$.nextTransaction").value("CM00"));
    }

    @Test
    void signonEditsMatchCosgn00c() throws Exception {
        mvc.perform(withJson(post("/api/auth/signon"), Map.of("userId", "", "password", "x")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Please enter User ID ..."));
        mvc.perform(withJson(post("/api/auth/signon"), Map.of("userId", "ADMIN001", "password", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Please enter Password ..."));
        mvc.perform(withJson(post("/api/auth/signon"), Map.of("userId", "NOBODY", "password", "PASSWORD")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("User not found. Try again ..."));
        mvc.perform(withJson(post("/api/auth/signon"), Map.of("userId", "ADMIN001", "password", "WRONG")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Wrong Password. Try again ..."));
    }

    @Test
    void apiRequiresToken() throws Exception {
        mvc.perform(get("/api/accounts/00000000001")).andExpect(status().isUnauthorized());
    }

    @Test
    void mainMenuOptions() throws Exception {
        mvc.perform(asUser(get("/api/menu/main")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(11))
                .andExpect(jsonPath("$[0].transactionId").value("CAVW"));
        mvc.perform(withJson(asUser(post("/api/menu/main/select")), Map.of("option", "3")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("CCLI"));
        mvc.perform(withJson(asUser(post("/api/menu/main/select")), Map.of("option", "99")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Please enter a valid option number..."));
    }

    @Test
    void adminMenuIsAdminOnly() throws Exception {
        mvc.perform(asUser(get("/api/menu/admin")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("No access - Admin Only option... "));
        mvc.perform(asAdmin(get("/api/menu/admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transactionId").value("CU00"));
    }
}
