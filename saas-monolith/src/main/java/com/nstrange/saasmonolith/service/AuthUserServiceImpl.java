package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

//import java.util.Collections;
import java.util.List;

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
}