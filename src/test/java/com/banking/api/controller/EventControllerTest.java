package com.banking.api.controller;

import com.banking.api.model.Account;
import com.banking.api.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testReset() throws Exception {
        mockMvc.perform(post("/reset"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));

        verify(accountService, times(1)).reset();
    }

    @Test
    void testDepositCreatesNewAccount() throws Exception {
        var account = new Account("100", 10);
        when(accountService.deposit("100", 10)).thenReturn(account);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"deposit\", \"destination\":\"100\", \"amount\":10}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.destination.id").value("100"))
                .andExpect(jsonPath("$.destination.balance").value(10))
                .andExpect(jsonPath("$.origin").doesNotExist());
    }

    @Test
    void testDepositIntoExistingAccount() throws Exception {
        var account = new Account("100", 20);
        when(accountService.deposit("100", 10)).thenReturn(account);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"deposit\", \"destination\":\"100\", \"amount\":10}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.destination.id").value("100"))
                .andExpect(jsonPath("$.destination.balance").value(20));
    }

    @Test
    void testWithdrawFromNonExistingAccount() throws Exception {
        when(accountService.withdraw("200", 10)).thenReturn(null);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"withdraw\", \"origin\":\"200\", \"amount\":10}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testWithdrawFromExistingAccount() throws Exception {
        Account account = new Account("100", 15);
        when(accountService.withdraw("100", 5)).thenReturn(account);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"withdraw\", \"origin\":\"100\", \"amount\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.origin.id").value("100"))
                .andExpect(jsonPath("$.origin.balance").value(15))
                .andExpect(jsonPath("$.destination").doesNotExist());
    }

    @Test
    void testTransferFromNonExistingAccount() throws Exception {
        when(accountService.transfer("200", "300", 15)).thenReturn(null);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"transfer\", \"origin\":\"200\", \"amount\":15, \"destination\":\"300\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testTransferFromExistingAccount() throws Exception {
        var origin = new Account("100", 0);
        var destination = new Account("300", 15);
        Map<String, Account> result = new HashMap<>();
        result.put("origin", origin);
        result.put("destination", destination);

        when(accountService.transfer("100", "300", 15)).thenReturn(result);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"transfer\", \"origin\":\"100\", \"amount\":15, \"destination\":\"300\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.origin.id").value("100"))
                .andExpect(jsonPath("$.origin.balance").value(0))
                .andExpect(jsonPath("$.destination.id").value("300"))
                .andExpect(jsonPath("$.destination.balance").value(15));
    }
}