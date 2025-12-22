package com.banking.api.controller;

import com.banking.api.dto.EventRequest;
import com.banking.api.dto.EventResponse;
import com.banking.api.dto.EventResponse.AccountDTO;
import com.banking.api.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventController {

    private final AccountService accountService;

    public EventController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/reset")
    public ResponseEntity<String> reset() {
        accountService.reset();
        return ResponseEntity.ok("OK");
    }

    @PostMapping("/event")
    public ResponseEntity<EventResponse> processEvent(@RequestBody EventRequest request) {
        return switch (request.getType()) {
            case "deposit"  -> handleDeposit(request);
            case "withdraw" -> handleWithdraw(request);
            case "transfer" -> handleTransfer(request);
            default         -> ResponseEntity.badRequest().build();
        };
    }

    private ResponseEntity<EventResponse> handleDeposit(EventRequest request) {
        var destination = accountService.deposit(
                request.getDestination(),
                request.getAmount());

        var response = new EventResponse();
        response.setDestination(
                new AccountDTO(destination.getId(), destination.getBalance()));

        return ResponseEntity.status(201).body(response);
    }

    private ResponseEntity<EventResponse> handleWithdraw(EventRequest request) {
        var origin = accountService.withdraw(
                request.getOrigin(),
                request.getAmount());

        if (origin == null) {
            return ResponseEntity.status(404).body(null);
        }

        var response = new EventResponse();
        response.setOrigin(
                new AccountDTO(origin.getId(), origin.getBalance()));

        return ResponseEntity.status(201).body(response);
    }

    private ResponseEntity<EventResponse> handleTransfer(EventRequest request) {
        var transferResult = accountService.transfer(
                request.getOrigin(),
                request.getDestination(),
                request.getAmount());

        if (transferResult == null) {
            return ResponseEntity.status(404).body(null);
        }

        var origin = transferResult.get("origin");
        var destination = transferResult.get("destination");

        var response = new EventResponse();
        response.setOrigin(
                new AccountDTO(origin.getId(), origin.getBalance()));
        response.setDestination(
                new AccountDTO(destination.getId(), destination.getBalance()));

        return ResponseEntity.status(201).body(response);
    }
}