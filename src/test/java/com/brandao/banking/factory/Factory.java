package com.brandao.banking.factory;

import java.time.LocalDateTime;

import com.brandao.banking.dtos.ClientRequestDto;
import com.brandao.banking.dtos.ClientResponseDto;
import com.brandao.banking.entities.Client;

public class Factory {

    public static Client createClient(){

        return new Client(1L, "Albertina", "12345678909", "albertina@email.com", "+5511998745522", LocalDateTime.now());
    }

    public static ClientResponseDto responseDto(){
        return new ClientResponseDto(1L, "Albertina", "12345678909", "albertina@email.com", "+5511998745522");
    }

    public static ClientRequestDto requestDto(){

        return new ClientRequestDto("Albertina", "12345678909", "albertina@email.com", "+5511998745522");
    }

}
