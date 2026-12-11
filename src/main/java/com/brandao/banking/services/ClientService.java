package com.brandao.banking.services;

import com.brandao.banking.Dtos.ClientRequestDto;
import com.brandao.banking.Dtos.ClientResponseDto;
import com.brandao.banking.entities.Client;
import com.brandao.banking.repositories.ClientRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ClientResponseDto findById(Long id) {

        Client entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found"));

        return new ClientResponseDto(entity);
    }

    public ClientResponseDto createNewClient(ClientRequestDto request) {

        Client client = requestToEntity(request);
        repository.save(client);

        return new ClientResponseDto(client);

    }

    @Transactional
    private Client requestToEntity(ClientRequestDto request) {

        return new Client(null, request.getName(), request.getDocument(),
                request.getEmail(), request.getEmail(), null);
    }

}