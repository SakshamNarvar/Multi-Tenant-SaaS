package com.nstrange.saasmonolith.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthUserUpdateRequest {
    private String email;
    private String password;
}

