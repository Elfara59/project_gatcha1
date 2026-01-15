package fr.gatcha.api_authentification.dtos;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
