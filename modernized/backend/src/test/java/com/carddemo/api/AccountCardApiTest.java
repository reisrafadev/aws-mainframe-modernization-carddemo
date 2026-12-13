package com.carddemo.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** COACTVWC / COACTUPC / COCRDLIC / COCRDSLC / COCRDUPC. */
class AccountCardApiTest extends ApiTestSupport {

    @Test
    void viewAccountJoinsXrefAccountAndCustomer() throws Exception {
        mvc.perform(asUser(get("/api/accounts/00000000001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accountId").value(1))
                .andExpect(jsonPath("$.data.creditLimit").value(2020.00))
                .andExpect(jsonPath("$.data.customer.firstName").value("Immanuel"))
                .andExpect(jsonPath("$.data.customer.state").value("NC"));
    }

    @Test
    void viewAccountEdits() throws Exception {
        mvc.perform(asUser(get("/api/accounts/0000000000A")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Account number must be a non zero 11 digit number"));
        mvc.perform(asUser(get("/api/accounts/00000099999")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Did not find this account in account card xref file"));
    }

    @Test
    void accountUpdateValidatesAndCommits() throws Exception {
        Map<String, Object> request = updateRequest(5);
        request.put("state", "XX");
        mvc.perform(withJson(asUser(post("/api/accounts/00000000005/validate")), request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("State: is not a valid state code"))
                .andExpect(jsonPath("$.field").value("state"));

        request = updateRequest(5);
        mvc.perform(withJson(asUser(post("/api/accounts/00000000005/validate")), request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No change detected with respect to values fetched."));

        // Real data contains values the COACTUPC edits reject (e.g. area code 439); fix them while changing FICO.
        request.put("ficoScore", "301");
        request.put("state", "WA");
        request.put("zip", "98101");
        request.put("phone1", Map.of("areaCode", "206", "prefix", "555", "lineNumber", "0101"));
        request.put("phone2", Map.of("areaCode", "206", "prefix", "555", "lineNumber", "0102"));
        mvc.perform(withJson(asUser(post("/api/accounts/00000000005/validate")), request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Changes validated.Press F5 to save"));
        mvc.perform(withJson(asUser(put("/api/accounts/00000000005")), request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Changes committed to database"))
                .andExpect(jsonPath("$.data.customer.ficoScore").value(301));

        // Stale version -> optimistic lock like the COACTUPC re-read compare.
        mvc.perform(withJson(asUser(put("/api/accounts/00000000005")), request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Record changed by some one else. Please review"));
    }

    @Test
    void cardListPagesSevenRows() throws Exception {
        mvc.perform(asUser(get("/api/cards")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cards.length()").value(7))
                .andExpect(jsonPath("$.hasNextPage").value(true));
        mvc.perform(asUser(get("/api/cards").param("accountId", "abc")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER"));
    }

    @Test
    void cardDetailAndUpdate() throws Exception {
        String card = "0500024453765740";
        String body = mvc.perform(asUser(get("/api/cards/" + card).param("accountId", "00000000050")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.embossedName").value("Aniya Von"))
                .andReturn().getResponse().getContentAsString();
        JsonNode data = read(body).get("data");

        Map<String, Object> update = new LinkedHashMap<>();
        update.put("accountId", "00000000050");
        update.put("embossedName", "Aniya 2");
        update.put("activeStatus", "Y");
        update.put("expiryMonth", text(data, "expiryMonth"));
        update.put("expiryYear", text(data, "expiryYear"));
        update.put("version", data.get("version").asLong());
        mvc.perform(withJson(asUser(post("/api/cards/" + card + "/validate")), update))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Card name can only contain alphabets and spaces"));

        update.put("embossedName", "Aniya B Von");
        update.put("expiryMonth", "13");
        mvc.perform(withJson(asUser(post("/api/cards/" + card + "/validate")), update))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Card expiry month must be between 1 and 12"));

        update.put("expiryMonth", text(data, "expiryMonth"));
        mvc.perform(withJson(asUser(put("/api/cards/" + card)), update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Changes committed to database"))
                .andExpect(jsonPath("$.data.embossedName").value("Aniya B Von"));
    }

    private static String text(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return v == null || v.isNull() ? "" : v.asText();
    }

    private Map<String, Object> updateRequest(long accountId) throws Exception {
        String body = mvc.perform(asUser(get("/api/accounts/" + String.format("%011d", accountId))))
                .andReturn().getResponse().getContentAsString();
        JsonNode a = read(body).get("data");
        JsonNode c = a.get("customer");
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("activeStatus", text(a, "activeStatus"));
        r.put("openDate", json.convertValue(a.get("openDateParts"), Map.class));
        r.put("expirationDate", json.convertValue(a.get("expirationDateParts"), Map.class));
        r.put("reissueDate", json.convertValue(a.get("reissueDateParts"), Map.class));
        r.put("creditLimit", text(a, "creditLimit"));
        r.put("cashCreditLimit", text(a, "cashCreditLimit"));
        r.put("currentBalance", text(a, "currentBalance"));
        r.put("currentCycleCredit", text(a, "currentCycleCredit"));
        r.put("currentCycleDebit", text(a, "currentCycleDebit"));
        r.put("groupId", text(a, "groupId"));
        r.put("ssn", json.convertValue(c.get("ssn"), Map.class));
        r.put("dateOfBirth", json.convertValue(c.get("dateOfBirthParts"), Map.class));
        r.put("ficoScore", text(c, "ficoScore"));
        r.put("firstName", text(c, "firstName"));
        r.put("middleName", text(c, "middleName"));
        r.put("lastName", text(c, "lastName"));
        r.put("addressLine1", text(c, "addressLine1"));
        r.put("addressLine2", text(c, "addressLine2"));
        r.put("city", text(c, "city"));
        r.put("state", text(c, "state"));
        String zip = text(c, "zip");
        r.put("zip", zip.length() > 5 ? zip.substring(0, 5) : zip);
        r.put("country", text(c, "country"));
        r.put("phone1", json.convertValue(c.get("phone1"), Map.class));
        r.put("phone2", json.convertValue(c.get("phone2"), Map.class));
        r.put("governmentId", text(c, "governmentId"));
        r.put("eftAccountId", text(c, "eftAccountId"));
        r.put("primaryCardHolder", text(c, "primaryCardHolder"));
        r.put("accountVersion", a.get("version").asLong());
        r.put("customerVersion", c.get("version").asLong());
        assertThat(r.get("ficoScore")).isNotEqualTo("301");
        return r;
    }
}
