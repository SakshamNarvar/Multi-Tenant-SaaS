package com.nstrange.saasmonolith.entity;

public record ErrorResponse(

        int code,
        String message
) {}