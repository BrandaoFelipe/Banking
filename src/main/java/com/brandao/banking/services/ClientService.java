package com.brandao.banking.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brandao.banking.dtos.ClientRequestDto;
import com.brandao.banking.dtos.ClientResponseDto;
import com.brandao.banking.entities.Client;
import com.brandao.banking.repositories.ClientRepository;
import com.brandao.banking.services.exceptions.ResourceAlreadyExistsException;
import com.brandao.banking.services.exceptions.ResourceNotFoundException;

@Service
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ClientResponseDto findById(Long id) {

        Client entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client with id: " + id + " not found"));

        return ClientResponseDto.from(entity);
    }

    @Transactional
    public ClientResponseDto createNewClient(ClientRequestDto request) {

        if (repository.existsByDocument(request.document())) {
            throw new ResourceAlreadyExistsException("Unable to complete registration with the provided details");
        }
        if (repository.existsByEmail(request.email())) {
            throw new ResourceAlreadyExistsException("Unable to complete registration with the provided details");
        }

        Client entity = requestToEntity(request);
        Client savedEntity = repository.save(entity);

        return ClientResponseDto.from(savedEntity);

    }

    private Client requestToEntity(ClientRequestDto request) {

        // takes off the formatting of the phone
        String phone = (request.phone() != null) ? request.phone().replaceAll("[^\\d+]", "") : null;

        return new Client(null, request.name(), request.document(),
                request.email(), phone, null);
    }

}