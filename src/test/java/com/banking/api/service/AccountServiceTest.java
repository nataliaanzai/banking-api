package com.banking.api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        accountService.reset();
    }

    @Test
    void testReset() {
        accountService.deposit("100", 10);

        accountService.reset();

        assertNull(accountService.getAccount("100"));
    }

    @Test
    void testGetAccountWhenNotExists() {
        var account = accountService.getAccount("999");

        assertNull(account);
    }

    @Test
    void testGetAccountWhenExists() {
        accountService.deposit("100", 10);

        var account = accountService.getAccount("100");

        assertNotNull(account);
        assertEquals("100", account.getId());
        assertEquals(10, account.getBalance());
    }

    @Test
    void testDepositCreatesNewAccount() {
        var account = accountService.deposit("100", 10);

        assertNotNull(account);
        assertEquals("100", account.getId());
        assertEquals(10, account.getBalance());
    }

    @Test
    void testDepositAddsToExistingAccount() {
        accountService.deposit("100", 10);

        var account = accountService.deposit("100", 5);

        assertEquals("100", account.getId());
        assertEquals(15, account.getBalance());
    }

    @Test
    void testWithdrawFromNonExistingAccount() {
        var account = accountService.withdraw("200", 10);

        assertNull(account);
    }

    @Test
    void testWithdrawFromExistingAccount() {
        accountService.deposit("100", 20);

        var account = accountService.withdraw("100", 5);

        assertNotNull(account);
        assertEquals("100", account.getId());
        assertEquals(15, account.getBalance());
    }

    @Test
    void testTransferFromNonExistingAccount() {
        var result = accountService.transfer("200", "300", 15);

        assertNull(result);
    }

    @Test
    void testTransferFromExistingAccount() {
        accountService.deposit("100", 15);

        var result = accountService.transfer("100", "300", 15);

        assertNotNull(result);

        var origin = result.get("origin");
        assertNotNull(origin);
        assertEquals("100", origin.getId());
        assertEquals(0, origin.getBalance());

        var destination = result.get("destination");
        assertNotNull(destination);
        assertEquals("300", destination.getId());
        assertEquals(15, destination.getBalance());
    }

    @Test
    void testTransferToExistingAccount() {
        accountService.deposit("100", 15);
        accountService.deposit("300", 10);

        var result = accountService.transfer("100", "300", 5);

        assertNotNull(result);
        assertEquals(10, result.get("origin").getBalance());
        assertEquals(15, result.get("destination").getBalance());
    }
}