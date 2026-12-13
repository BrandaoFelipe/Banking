package com.brandao.banking.dtos;

import com.brandao.banking.entities.Client;

public record ClientResponseDto(
        Long id,
        String name,
        String email,
        String document,
        String phone

)

{

    public static ClientResponseDto from(Client entity) {
        return new ClientResponseDto(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getDocument(),
                entity.getPhone());
    }

    @Override
    public String toString() {
        return "ClientResponseDto[name=" + name + ", email=" + email + ", document=***, phone=***]";
    }
}
