package com.banking.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventResponse {

    private AccountDTO origin;
    private AccountDTO destination;

    public static class AccountDTO {
        private String id;
        private int balance;

        public AccountDTO(String id, int balance) {
            this.id = id;
            this.balance = balance;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public int getBalance() {
            return balance;
        }

        public void setBalance(int balance) {
            this.balance = balance;
        }
    }

    public AccountDTO getOrigin() {
        return origin;
    }

    public void setOrigin(AccountDTO origin) {
        this.origin = origin;
    }

    public AccountDTO getDestination() {
        return destination;
    }

    public void setDestination(AccountDTO destination) {
        this.destination = destination;
    }
}