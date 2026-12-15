package com.carddemo.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.carddemo.domain.DailyTransaction;
import com.carddemo.repository.CardTransactionRepository;
import com.carddemo.repository.DailyTransactionRepository;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** COTRN00C - COTRN02C, COBIL00C, CORPT00C and the CBTRN02C posting performed after the import. */
class TransactionBillingReportApiTest extends ApiTestSupport {

    @Autowired
    DailyTransactionRepository daily;

    @Autowired
    CardTransactionRepository transactions;

    @Test
    void importedDailyTransactionsWerePostedWithRejects() {
        long posted = daily.countByStatus(DailyTransaction.STATUS_POSTED);
        long rejected = daily.countByStatus(DailyTransaction.STATUS_REJECTED);
        assertThat(posted + rejected).isEqualTo(300);
        assertThat(rejected).isEqualTo(38);
        assertThat(daily.findByStatusOrderByTranId(DailyTransaction.STATUS_REJECTED))
                .allSatisfy(d -> assertThat(d.getRejectCode()).isEqualTo(102));
        assertThat(transactions.count()).isGreaterThanOrEqualTo(posted);
    }

    @Test
    void listAndViewTransactions() throws Exception {
        mvc.perform(asUser(get("/api/transactions")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactions.length()").value(10))
                .andExpect(jsonPath("$.transactions[0].transactionId").value("0000000000683580"));
        mvc.perform(asUser(get("/api/transactions/0000000000683580")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amountFormatted").value("+00000504.77"))
                .andExpect(jsonPath("$.merchantName").value("Abshire-Lowe"));
        mvc.perform(asUser(get("/api/transactions/0000000000000001")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Transaction ID NOT found..."));
    }

    @Test
    void addTransactionEditsAndConfirmation() throws Exception {
        Map<String, String> r = new HashMap<>(Map.ofEntries(
                Map.entry("cardNumber", "0500024453765740"), Map.entry("typeCode", "01"),
                Map.entry("categoryCode", "0001"), Map.entry("source", "POS TERM"),
                Map.entry("description", "Unit test purchase"), Map.entry("amount", "12.34"),
                Map.entry("origDate", "2024-01-15"), Map.entry("procDate", "2024-01-15"),
                Map.entry("merchantId", "123456789"), Map.entry("merchantName", "Test Merchant"),
                Map.entry("merchantCity", "Seattle"), Map.entry("merchantZip", "98101"), Map.entry("confirm", "Y")));
        mvc.perform(withJson(asUser(post("/api/transactions")), r))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Amount should be in format -99999999.99"));
        r.put("amount", "+00000012.34");
        r.put("origDate", "2024-02-30");
        mvc.perform(withJson(asUser(post("/api/transactions")), r))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Orig Date - Not a valid date..."));
        r.put("origDate", "2024-01-15");
        r.put("confirm", "");
        mvc.perform(withJson(asUser(post("/api/transactions")), r))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Confirm to add this transaction..."));
        r.put("confirm", "Y");
        mvc.perform(withJson(asUser(post("/api/transactions")), r))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.startsWith(
                        "Transaction added successfully.  Your Tran ID is")));
    }

    @Test
    void billPaymentPaysFullBalance() throws Exception {
        String body = mvc.perform(asUser(get("/api/bill-payments/00000000003")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        BigDecimal balance = new BigDecimal(read(body).get("currentBalance").asText());
        assertThat(balance).isPositive();

        mvc.perform(withJson(asUser(post("/api/bill-payments")), Map.of("accountId", "00000000003", "confirm", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Confirm to make a bill payment..."));
        mvc.perform(withJson(asUser(post("/api/bill-payments")), Map.of("accountId", "00000000003", "confirm", "Y")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.newBalance").value(0.0))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.startsWith(
                        "Payment successful.  Your Transaction ID is")));
        mvc.perform(withJson(asUser(post("/api/bill-payments")), Map.of("accountId", "00000000003", "confirm", "Y")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("You have nothing to pay..."));
    }

    @Test
    void reportSubmissionEdits() throws Exception {
        mvc.perform(withJson(asUser(post("/api/reports/transactions")),
                        Map.of("reportType", "custom", "startMonth", "13", "startDay", "01", "startYear", "2022",
                                "endMonth", "12", "endDay", "31", "endYear", "2022", "confirm", "Y")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Start Date - Not a valid Month..."));
        mvc.perform(withJson(asUser(post("/api/reports/transactions")),
                        Map.of("reportType", "monthly", "confirm", "Y")))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value("Monthly report submitted for printing ..."));
    }
}
