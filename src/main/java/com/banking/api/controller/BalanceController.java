package com.banking.api.controller;

import com.banking.api.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController {

    private final AccountService accountService;

    public BalanceController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/balance")
    public ResponseEntity<Integer> getBalance(@RequestParam("account_id") String accountId) {
        var account = accountService.getAccount(accountId);

        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(0);
        }

        return ResponseEntity.ok(account.getBalance());
    }
}