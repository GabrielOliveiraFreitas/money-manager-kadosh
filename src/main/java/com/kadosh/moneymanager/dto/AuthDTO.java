package com.kadosh.moneymanager.dto;

import java.util.Objects;

public class AuthDTO {

    private String email;
    private String password;
    private String token;

    public AuthDTO() {}

    public AuthDTO(String email, String password, String token) {
        this.email = email;
        this.password = password;
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AuthDTO authDTO = (AuthDTO) o;
        return Objects.equals(email, authDTO.email) && Objects.equals(password, authDTO.password) && Objects.equals(token, authDTO.token);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, password, token);
    }

}