package com.campusnexus.dto;

import jakarta.validation.constraints.NotBlank;

public class QrVerifyRequest {
    @NotBlank
    private String token;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
