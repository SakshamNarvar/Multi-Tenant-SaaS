package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.service.TenantService;
import com.nstrange.saasmonolith.service.AuthUserServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TenantController {

    @Autowired
    private AuthUserServiceImpl userDetailsService;
    @Autowired
    private TenantService tenantService;

    @PostMapping("/tenant/v1/tenant-signup")
    public ResponseEntity<TenantResponse> tenantSignUp(@RequestBody @Valid TenantCreateRequest tenantDto) {
        TenantResponse response = tenantService.createTenant(tenantDto);
        return ResponseEntity.ok(response);
    }

}
