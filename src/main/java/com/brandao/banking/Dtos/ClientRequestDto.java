package com.brandao.banking.Dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.validator.constraints.br.CPF;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClientRequestDto {

    @NotBlank
    @Size(min = 3, max = 80, message = "required")
    private String name;

    @Email
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "CPF is required")
    @Pattern(regexp = "\\d{11}", message = "CPF must contain exactly 11 digits without punctuation")
    @CPF(message = "Invalid CPF")
    private String document;

    @Size(min = 8, max = 20, message = "Phone number must be between 8 and 20 characters")
    @Pattern(
            regexp = "^(\\+55\\s?)?(\\(?\\d{2}\\)?\\s?)?9?\\d{4}-?\\d{4}$",
            message = "Phone number contains invalid characters or is blank"
    )
    private String phone;
}
