package com.carddemo.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Base class for MockMvc tests. The context loads the app/data ASCII datasets and the USRSEC unload through
 * the regular import path (and runs the CBTRN02C posting once), so tests run on the same data as the mainframe.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    private static String adminToken;
    private static String userToken;

    protected String adminToken() throws Exception {
        if (adminToken == null) {
            adminToken = signon("ADMIN001", "PASSWORD");
        }
        return adminToken;
    }

    protected String userToken() throws Exception {
        if (userToken == null) {
            userToken = signon("USER0001", "PASSWORD");
        }
        return userToken;
    }

    protected String signon(String user, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/signon").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(java.util.Map.of("userId", user, "password", password))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("token").asText();
    }

    protected MockHttpServletRequestBuilder asUser(MockHttpServletRequestBuilder request) throws Exception {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken());
    }

    protected MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder request) throws Exception {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken());
    }

    protected MockHttpServletRequestBuilder withJson(MockHttpServletRequestBuilder request, Object body)
            throws Exception {
        return request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
    }

    protected JsonNode read(String content) throws Exception {
        return json.readTree(content);
    }
}
