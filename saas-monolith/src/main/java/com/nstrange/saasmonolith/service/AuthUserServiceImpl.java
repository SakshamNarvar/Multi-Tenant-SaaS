package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class AuthUserServiceImpl implements UserDetailsService {

    private final AuthUserRepo authUserRepo;

    public AuthUserServiceImpl(AuthUserRepo authUserRepo) {
        this.authUserRepo = authUserRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AuthUser authUser = authUserRepo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                authUser.getEmail(),
                authUser.getPassword(),
                Collections.emptyList() // Roles/Authorities are mapped during login using TenantUser later
        );
    }
}
