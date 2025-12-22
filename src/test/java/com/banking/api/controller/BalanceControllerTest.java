package com.banking.api.controller;

import com.banking.api.model.Account;
import com.banking.api.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BalanceController.class)
class BalanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testGetBalanceForNonExistingAccount() throws Exception {
        when(accountService.getAccount("1234")).thenReturn(null);

        mockMvc.perform(get("/balance")
                        .param("account_id", "1234"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("0"));
    }

    @Test
    void testGetBalanceForExistingAccount() throws Exception {
        var account = new Account("100", 20);
        when(accountService.getAccount("100")).thenReturn(account);

        mockMvc.perform(get("/balance")
                        .param("account_id", "100"))
                .andExpect(status().isOk())
                .andExpect(content().string("20"));
    }
}