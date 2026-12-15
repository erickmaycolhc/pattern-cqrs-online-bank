package com.online.bank.query.repository;

import com.online.bank.query.entities.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<AccountTransaction, Long> {

    AccountTransaction findFirstByAccountIdOrderByTimestampDesc(String accountId);
}
