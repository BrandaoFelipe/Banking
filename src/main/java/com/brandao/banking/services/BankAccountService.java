package com.brandao.banking.services;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brandao.banking.repositories.BankAccountRepository;

@Service
public class BankAccountService {

    private final BankAccountRepository repository;

    public BankAccountService(BankAccountRepository repository) {
        this.repository = repository;
    }    

    @Retryable(includes = ObjectOptimisticLockingFailureException.class, 
        maxRetries = 3, delay = 60) //retryable is used together with @version to retry the transactions blocked by @version 
    @Transactional
    public void balance() { } //I'll leave it here for me not to forget

    
}