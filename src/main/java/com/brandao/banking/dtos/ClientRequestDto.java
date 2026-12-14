package com.brandao.banking.dtos;

import org.hibernate.validator.constraints.br.CPF;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRequestDto(

        @NotBlank(message = "Name is required") 
        @Size(min = 3, max = 80, message = "name must have at least 7 caracters and max of 80") 
        String name,

        @Email 
        @NotBlank(message = "Email is required") 
        String email,

        @NotBlank(message = "CPF is required") 
        @Pattern(regexp = "\\d{11}", message = "CPF must contain exactly 11 digits without punctuation")
        @CPF 
        String document,

        @Size(min = 8, max = 20, message = "Phone number must be between 8 and 20 characters") 
        @Pattern(regexp = "^(\\+55\\s?)?(\\(?\\d{2}\\)?\\s?)?9?\\d{4}-?\\d{4}$", 
                    message = "Phone number contains invalid characters or is blank")
        @NotBlank(message = "Phone is required")             
        String phone
) 
    {
        public ClientRequestDto {
        email = (email != null) ? email.trim().toLowerCase() : null;
        name = (name != null) ? name.trim().toLowerCase() : null;
        }
        
        @Override
        public String toString() {
        return "ClientRequestDto[name=" + name + ", email=" + email + ", document=***, phone=***]";
        }
    }
