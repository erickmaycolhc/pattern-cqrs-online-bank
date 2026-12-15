package com.online.bank.query.controllers;

import com.online.bank.query.entities.Account;
import com.online.bank.query.queries.GetAccountById;
import com.online.bank.query.queries.GetAllAccounts;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.queryhandling.gateway.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/query/account")
@RequiredArgsConstructor
public class AccountQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/list")
    public CompletableFuture<List<Account>> listAccounts(){
        return queryGateway.queryMany(new GetAllAccounts(),Account.class);
    }

    @GetMapping("/byId/{id}")
    public CompletableFuture<Account> listById(@PathVariable String id){
        return queryGateway.query(new GetAccountById(id), Account.class);
    }
}
