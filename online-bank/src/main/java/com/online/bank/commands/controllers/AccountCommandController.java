package com.online.bank.commands.controllers;

import com.online.bank.commandApi.commands.CreateAccountCommand;
import com.online.bank.commandApi.commands.CreditAccountCommand;
import com.online.bank.commandApi.commands.DebitAccountCommand;
import com.online.bank.commandApi.dtos.CreateAccountRequestDto;
import com.online.bank.commandApi.dtos.CreditAccountRequestDto;
import com.online.bank.commandApi.dtos.DebitAccountRequestDto;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/commands/account")
@RequiredArgsConstructor
public class AccountCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/create")
    public CompletableFuture<String> createNewAccount(@RequestBody CreateAccountRequestDto dto) {
        String id = UUID.randomUUID().toString();

        return commandGateway.send(new CreateAccountCommand(
                        id,
                        dto.getCurrency(),
                        dto.getInitialBalance()))
                .getResultMessage()
                .thenApply(result -> id);
    }

    @PostMapping("/credit")
    public CompletableFuture<String> makeCredit(@RequestBody CreditAccountRequestDto dto) {

        return commandGateway.send(new CreditAccountCommand(
                        dto.getAccountId(),
                        dto.getCurrency(),
                        dto.getAmount()))
                .getResultMessage()
                .thenApply(result -> dto.getAccountId());
    }

    @PostMapping("/debit")
    public CompletableFuture<String> makeDebit(@RequestBody DebitAccountRequestDto dto) {

        return commandGateway.send(new DebitAccountCommand(
                        dto.getAccountId(),
                        dto.getCurrency(),
                        dto.getAmount()))
                .getResultMessage()
                .thenApply(result -> dto.getAccountId());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception){
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
