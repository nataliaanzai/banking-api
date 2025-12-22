package com.banking.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventResponse {

    private final AccountDTO origin;
    private final AccountDTO destination;

    public EventResponse(AccountDTO origin, AccountDTO destination) {
        this.origin = origin;
        this.destination = destination;
    }

    public AccountDTO getOrigin() {
        return origin;
    }

    public AccountDTO getDestination() {
        return destination;
    }

    public static class AccountDTO {
        private final String id;
        private final int balance;

        public AccountDTO(String id, int balance) {
            this.id = id;
            this.balance = balance;
        }

        public String getId() {
            return id;
        }

        public int getBalance() {
            return balance;
        }
    }
}