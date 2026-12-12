package com.brandao.banking.services;

import com.brandao.banking.Dtos.ClientRequestDto;
import com.brandao.banking.Dtos.ClientResponseDto;
import com.brandao.banking.entities.Client;
import com.brandao.banking.repositories.ClientRepository;
import com.brandao.banking.services.exceptions.ResourceAlreadyExistsException;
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

        if (repository.existsByDocument(request.getDocument())) {
            throw new ResourceAlreadyExistsException("Client already registered with document: " + request.getDocument());
        }
        if (repository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Client already registered with email: " + request.getEmail());
        }

        Client client = requestToEntity(request);
        repository.save(client);

        return new ClientResponseDto(client);

    }

    @Transactional
    private Client requestToEntity(ClientRequestDto request) {

        //takes off the formatting of the phone
        String phone = (request.getPhone() != null) ?
                request.getPhone().replaceAll("[^\\d+]", "") : null;

        return new Client(null, request.getName(), request.getDocument(),
                request.getEmail(), phone, null);
    }

}