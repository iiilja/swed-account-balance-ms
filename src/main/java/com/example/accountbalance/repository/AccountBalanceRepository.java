package com.example.accountbalance.repository;

import com.example.accountbalance.model.AccountBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountBalanceRepository extends JpaRepository<AccountBalance, Long> {

    Optional<AccountBalance> findByAccountIdAndCurrency(String accountId, String currency);

    List<AccountBalance> findByAccountId(String accountId);
}
