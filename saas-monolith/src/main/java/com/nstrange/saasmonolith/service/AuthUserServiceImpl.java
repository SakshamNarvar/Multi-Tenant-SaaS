package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

//import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class AuthUserServiceImpl implements UserDetailsService {

    private final AuthUserRepo authUserRepo;

    public AuthUserServiceImpl(AuthUserRepo authUserRepo) {
        this.authUserRepo = authUserRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.info("Loading user by email: {}", email);
        AuthUser authUser = authUserRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        log.info("User found: {}", authUser.getEmail());

        List<GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority(
                        "ROLE_" + authUser.getRole().name()
                ));
        return new org.springframework.security.core.userdetails.User(
                authUser.getEmail(),
                authUser.getPassword(),
                authorities
        );
    }

    public String getUserByEmail(String email) {
        log.info("Retrieving user by email: {}", email);
        return Optional.of(authUserRepo.findAuthUserByEmail(email)).map(AuthUser::getEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}