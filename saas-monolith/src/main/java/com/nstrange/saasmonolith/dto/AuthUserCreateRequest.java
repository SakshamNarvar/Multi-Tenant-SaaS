package com.nstrange.saasmonolith.dto;

import lombok.Getter;

@Getter
public class AuthUserCreateRequest {
    private String email;
    private String password;
}

