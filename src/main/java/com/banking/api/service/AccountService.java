package com.banking.api.service;

import com.banking.api.model.Account;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AccountService {

    private final Map<String, Account> accounts = new HashMap<>();

    public void reset() {
        accounts.clear();
    }

    public Account getAccount(String accountId) {
        return accounts.get(accountId);
    }

    public Account deposit(String accountId, int amount) {
        var account = accounts.get(accountId);

        if (account == null) {
            account = new Account(accountId, amount);
            accounts.put(accountId, account);
        } else {
            account.setBalance(account.getBalance() + amount);
        }

        return account;
    }

    public Account withdraw(String accountId, int amount) {
        var account = accounts.get(accountId);

        if (account == null) {
            return null;
        }

        account.setBalance(account.getBalance() - amount);
        return account;
    }

    public Map<String, Account> transfer(String originId, String destinationId, int amount) {
        var origin = withdraw(originId, amount);

        if (origin == null) {
            return null;
        }

        var destination = deposit(destinationId, amount);

        Map<String, Account> result = new HashMap<>();
        result.put("origin", origin);
        result.put("destination", destination);

        return result;
    }
}