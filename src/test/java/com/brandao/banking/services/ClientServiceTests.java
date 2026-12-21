package com.brandao.banking.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.brandao.banking.dtos.ClientRequestDto;
import com.brandao.banking.dtos.ClientResponseDto;
import com.brandao.banking.entities.Client;
import com.brandao.banking.factory.Factory;
import com.brandao.banking.repositories.ClientRepository;
import com.brandao.banking.services.exceptions.ResourceAlreadyExistsException;
import com.brandao.banking.services.exceptions.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
public class ClientServiceTests {

    @InjectMocks
    private ClientService service;

    @Mock
    private ClientRepository repository;

    private Long existingId;
    private Long nonExistantId;
    private Client client;
    private ClientResponseDto expectedDto;
    private ClientRequestDto requestDto;

    @BeforeEach
    void setUp() throws Exception {

        existingId = 1L;
        nonExistantId = 999L;
        client = Factory.createClient();
        expectedDto = Factory.responseDto();
        requestDto = Factory.requestDto();
    }

    @Test
    public void findByIdShouldReturnClientWhenIdExists() {

        Mockito.when(repository.findById(existingId)).thenReturn(Optional.of(client));

        ClientResponseDto response = service.findById(existingId);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(expectedDto, response);

        Mockito.verify(repository, times(1)).findById(existingId);
        Mockito.verifyNoMoreInteractions(repository);

    }

    @Test
    public void findByIdShouldThrowResourceNotFoundExceptionWhenNonExistantId() {

        Mockito.when(repository.findById(nonExistantId)).thenReturn(Optional.empty());

        Assertions.assertThrows(ResourceNotFoundException.class, () -> {
            service.findById(nonExistantId);
        });

        Mockito.verify(repository, times(1)).findById(nonExistantId);
        Mockito.verifyNoMoreInteractions(repository);
    }

    @Test
    public void createNewClientShouldCreateClientWhenClientRequestDtoIsValid() {

        Mockito.when(repository.existsByDocument(requestDto.document())).thenReturn(false);
        Mockito.when(repository.existsByEmail(requestDto.email())).thenReturn(false);
        Mockito.when(repository.save(any(Client.class))).thenReturn(client);

        ClientResponseDto response = service.createNewClient(requestDto);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(expectedDto, response);

        ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);

        Mockito.verify(repository, times(1)).existsByDocument(requestDto.document());
        Mockito.verify(repository, times(1)).existsByEmail(requestDto.email());
        Mockito.verify(repository, times(1)).save(clientCaptor.capture());
        Mockito.verifyNoMoreInteractions(repository);

        Client savedClient = clientCaptor.getValue();
        Assertions.assertEquals(requestDto.name(), savedClient.getName());
        Assertions.assertEquals(requestDto.document(), savedClient.getDocument());
        Assertions.assertEquals(requestDto.email(), savedClient.getEmail());
        Assertions.assertEquals(requestDto.phone(), savedClient.getPhone());

    }

    @Test
    public void createNewClientShouldCreateClientEvenWhenEmailAndPhoneNumberAreNotNormalized() {

        Mockito.when(repository.existsByDocument(requestDto.document())).thenReturn(false);
        Mockito.when(repository.existsByEmail(requestDto.email())).thenReturn(false);
        Mockito.when(repository.save(any(Client.class))).thenReturn(client);

        ClientRequestDto unnormalizedRequest = new ClientRequestDto(requestDto.name(),
                requestDto.document(), "   AlBeRtInA@eMaIl.Com  ", " +5511998745522     ");

        ClientResponseDto response = service.createNewClient(unnormalizedRequest);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(expectedDto, response);

        ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);

        Mockito.verify(repository, times(1)).existsByDocument(requestDto.document());
        Mockito.verify(repository, times(1)).existsByEmail(requestDto.email());
        Mockito.verify(repository, times(1)).save(clientCaptor.capture());
        Mockito.verifyNoMoreInteractions(repository);

        Client savedClient = clientCaptor.getValue();
        Assertions.assertEquals(expectedDto.name(), savedClient.getName());
        Assertions.assertEquals(expectedDto.document(), savedClient.getDocument());
        Assertions.assertEquals(expectedDto.email(), savedClient.getEmail());
        Assertions.assertEquals(expectedDto.phone(), savedClient.getPhone());

    }

    @Test
    public void createNewClientShouldThrowResourceAlreadyExistsExceptionWhenDocumentAlreadyExists() {

        Mockito.when(repository.existsByDocument(requestDto.document())).thenReturn(true);

        Assertions.assertThrows(ResourceAlreadyExistsException.class, () -> {
            service.createNewClient(requestDto);
        });

        Mockito.verify(repository, times(1)).existsByDocument(requestDto.document());
        Mockito.verifyNoMoreInteractions(repository);
    }

    @Test
    public void createNewClientShouldThrowResourceAlreadyExistsExceptionWhenEmailAlreadyExists() {

        Mockito.when(repository.existsByEmail(requestDto.email())).thenReturn(true);

        Assertions.assertThrows(ResourceAlreadyExistsException.class, () -> {
            service.createNewClient(requestDto);
        });

        Mockito.verify(repository, times(1)).existsByDocument(requestDto.document());
        Mockito.verify(repository, times(1)).existsByEmail(requestDto.email());
        Mockito.verifyNoMoreInteractions(repository);
    }

}
