package com.brandao.banking.Dtos;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClientRequestDto {
    private String name;
    private String email;
    private String document;
    private String phone;
}
