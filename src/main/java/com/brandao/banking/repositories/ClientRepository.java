package com.brandao.banking.repositories;

import com.brandao.banking.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    Boolean existsByEmail(String email);
    Boolean existsByDocument(String document);
}
