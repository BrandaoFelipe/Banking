package com.brandao.banking.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.brandao.banking.entities.BankAccount;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    boolean existsByAccountNumber(String accountNumber);
    
    @Query(nativeQuery = true, value = "SELECT * FROM bank_accounts WHERE bank_accounts.client_id = :clientId")
    List<BankAccount> searchBankAccountsByClientId(long clientId);
}
