package com.online.bank.query.services;

import com.online.bank.commandApi.enums.TransactionType;
import com.online.bank.commandApi.events.AccountCreatedEvent;
import com.online.bank.commandApi.events.AccountCreditEvent;
import com.online.bank.commandApi.events.AccountDebitEvent;
import com.online.bank.query.dto.AccountWatchEvent;
import com.online.bank.query.entities.Account;
import com.online.bank.query.entities.AccountTransaction;
import com.online.bank.query.queries.GetAccountBalanceStream;
import com.online.bank.query.queries.GetAccountById;
import com.online.bank.query.queries.GetAllAccounts;
import com.online.bank.query.repository.AccountRepository;
import com.online.bank.query.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.messaging.eventhandling.EventMessage;
import org.axonframework.messaging.eventhandling.annotation.EventHandler;
import org.axonframework.messaging.queryhandling.QueryUpdateEmitter;
import org.axonframework.messaging.queryhandling.annotation.QueryHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class AccountEventHandlerService {

    private final AccountRepository accountRepository;

    private final TransactionRepository transactionRepository;


    @EventHandler
    public void onAccountCreated(AccountCreatedEvent accountCreatedEvent, EventMessage event){
        log.info("*****************************");
        log.info("AccountCreatedEvent received");

        Account account = new Account();
        account.setId(accountCreatedEvent.getId());
        account.setBalance(accountCreatedEvent.getBalance());
        account.setStatus(accountCreatedEvent.getStatus());
        account.setCurrency(accountCreatedEvent.getCurrency());
        account.setCreateAt(event.timestamp());
        accountRepository.save(account);

    }

    @EventHandler
    public void onAccountCredit(AccountCreditEvent accountCreditEvent, EventMessage event, QueryUpdateEmitter queryUpdateEmitter){
        log.info("****************************");
        log.info("AccountCreditEvent received");

        Account account = accountRepository.findById(accountCreditEvent.getId())
                .orElseThrow(() -> new IllegalStateException("Account not registered: " + accountCreditEvent.getId()));

        AccountTransaction accountTransaction = AccountTransaction.builder()
                .timestamp(event.timestamp())
                .amount(accountCreditEvent.getAmount())
                .transactionType(TransactionType.CREDIT)
                .account(account)
                .build();
        transactionRepository.save(accountTransaction);

        account.setBalance(account.getBalance().add(accountCreditEvent.getAmount()));
        accountRepository.save(account);

        AccountWatchEvent accountWatchEvent = new AccountWatchEvent(
                accountTransaction.getTimestamp(),
                account.getId(),
                account.getBalance(),
                accountTransaction.getTransactionType(),
                accountTransaction.getAmount()
        );

        queryUpdateEmitter.emit(GetAccountBalanceStream.class, (query) -> (query.getAccountId().equals(account.getId())), accountWatchEvent);
    }

    @EventHandler
    public void onAccountDebit(AccountDebitEvent accountDebitEvent, EventMessage event, QueryUpdateEmitter queryUpdateEmitter){
        log.info("******************************");
        log.info("AccountDebitEvent received");

        Account account = accountRepository.findById(accountDebitEvent.getId())
                .orElseThrow(() -> new IllegalStateException("Account not registered: " + accountDebitEvent.getId()));

        AccountTransaction accountTransaction = AccountTransaction.builder()
                .timestamp(event.timestamp())
                .amount(accountDebitEvent.getAmount())
                .transactionType(TransactionType.DEBIT)
                .account(account)
                .build();
        transactionRepository.save(accountTransaction);

        account.setBalance(account.getBalance().subtract(accountDebitEvent.getAmount()));
        accountRepository.save(account);

        AccountWatchEvent accountWatchEvent = new AccountWatchEvent(
                accountTransaction.getTimestamp(),
                account.getId(),
                account.getBalance(),
                accountTransaction.getTransactionType(),
                accountTransaction.getAmount()
        );

        queryUpdateEmitter.emit(GetAccountBalanceStream.class, (query) -> (query.getAccountId().equals(account.getId())), accountWatchEvent);
    }

    @QueryHandler
    public List<Account> handleGetAllAccounts(GetAllAccounts query){
        return accountRepository.findAll();
    }

    @QueryHandler
    public Account handleGetAccountById(GetAccountById query){
        return accountRepository.findById(query.getAccountId())
                .orElseThrow(() -> new IllegalStateException("Account not registered: " + query.getAccountId()));
    }

    @QueryHandler
    public AccountWatchEvent handleGetAccountBalanceStream(GetAccountBalanceStream query){
        Account account = accountRepository.findById(query.getAccountId())
                .orElseThrow(() -> new IllegalStateException("Account not registered: " + query.getAccountId()));

        AccountTransaction accountTransaction = transactionRepository.findFirstByAccountIdOrderByTimestampDesc(query.getAccountId());

        if(accountTransaction != null){
            return new AccountWatchEvent(
                    accountTransaction.getTimestamp(),
                    account.getId(),
                    account.getBalance(),
                    accountTransaction.getTransactionType(),
                    accountTransaction.getAmount()
            );
        }

        return null;
    }


}
