package com.brandao.banking.Dtos;

import com.brandao.banking.entities.Client;
import lombok.Getter;

@Getter
public class ClientResponseDto {

    private Long id;
    private String name;
    private String email;
    private String document;
    private String phone;

    public ClientResponseDto(Client client){
        this.id = client.getId();
        this.name = client.getName();
        this.email = client.getEmail();
        this.document = client.getDocument();
        this.phone = client.getPhone();
    }
}
