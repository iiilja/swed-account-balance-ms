package com.example.accountbalance.controller;

import com.example.accountbalance.dto.CreditRequest;
import com.example.accountbalance.dto.DebitRequest;
import com.example.accountbalance.dto.ExchangeRequest;
import com.example.accountbalance.service.ExternalLoggingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AccountControllerTest {

    private static final String API_KEY_HEADER = "X-API-Key";
    private static final String API_KEY_VALUE  = "changeme-dev-key";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ExternalLoggingService externalLoggingService;

    @Test
    void creditAndGetBalance() throws Exception {
        var creditRequest = new CreditRequest("EUR", new BigDecimal("1000"));

        mockMvc.perform(post("/api/accounts/acc1/credit")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creditRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(1000.0));

        mockMvc.perform(get("/api/accounts/acc1/balance")
                        .header(API_KEY_HEADER, API_KEY_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId", is("acc1")))
                .andExpect(jsonPath("$.balances.EUR").value(1000.0));
    }

    @Test
    void debitReducesBalance() throws Exception {
        var creditRequest = new CreditRequest("EUR", new BigDecimal("500"));
        var debitRequest = new DebitRequest("EUR", new BigDecimal("200"));

        mockMvc.perform(post("/api/accounts/acc1/credit")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creditRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/accounts/acc1/debit")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(debitRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(300.0));
    }

    @Test
    void debitInsufficientFundsReturns400() throws Exception {
        var creditRequest = new CreditRequest("EUR", new BigDecimal("100"));
        var debitRequest = new DebitRequest("EUR", new BigDecimal("200"));

        mockMvc.perform(post("/api/accounts/acc1/credit")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creditRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/accounts/acc1/debit")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(debitRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exchangeBetweenCurrencies() throws Exception {
        var creditRequest = new CreditRequest("EUR", new BigDecimal("1000"));
        var exchangeRequest = new ExchangeRequest("EUR", "USD", new BigDecimal("100"));

        mockMvc.perform(post("/api/accounts/acc1/credit")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creditRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/accounts/acc1/exchange")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(exchangeRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balances.EUR").value(900.0))
                .andExpect(jsonPath("$.balances.USD").value(108.0));
    }

    @Test
    void unsupportedCurrencyReturns400() throws Exception {
        var creditRequest = new CreditRequest("JPY", new BigDecimal("1000"));

        mockMvc.perform(post("/api/accounts/acc1/credit")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creditRequest)))
                .andExpect(status().isBadRequest());
    }
}
