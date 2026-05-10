package com.guilherme.usersapi.dto;

import jakarta.validation.constraints.*;

public class UpdateUserRequest {

    @Size(min = 2, max = 50)
    private String name;

    @Email(message = "Email inválido")
    private String email;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}