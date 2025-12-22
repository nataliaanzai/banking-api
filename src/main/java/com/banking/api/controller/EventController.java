package com.banking.api.controller;

import com.banking.api.dto.EventRequest;
import com.banking.api.dto.EventResponse;
import com.banking.api.model.Account;
import com.banking.api.service.AccountService;
import org.springframework.http.ResponseEntity;
import com.banking.api.dto.EventResponse.AccountDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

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
        var response = new EventResponse();

        switch (request.getType()) {
            case "deposit":
                var destination = accountService.deposit(request.getDestination(), request.getAmount());
                response.setDestination(new AccountDTO(destination.getId(), destination.getBalance()));

                return ResponseEntity.status(201).body(response);

            case "withdraw":
                var origin = accountService.withdraw(request.getOrigin(), request.getAmount());

                if (origin == null) {
                    return ResponseEntity.status(404).body(null);
                }

                response.setOrigin(new AccountDTO(origin.getId(), origin.getBalance()));

                return ResponseEntity.status(201).body(response);

            case "transfer":
                Map<String, Account> transferResult = accountService.transfer(
                        request.getOrigin(),
                        request.getDestination(),
                        request.getAmount());

                if (transferResult == null) {
                    return ResponseEntity.status(404).body(null);
                }

                var originAccount = transferResult.get("origin");
                Account destinationAccount = transferResult.get("destination");
                response.setOrigin(new AccountDTO(originAccount.getId(), originAccount.getBalance()));
                response.setDestination(new AccountDTO(destinationAccount.getId(), destinationAccount.getBalance()));

                return ResponseEntity.status(201).body(response);

            default:
                return ResponseEntity.badRequest().body(null);
        }
    }
}