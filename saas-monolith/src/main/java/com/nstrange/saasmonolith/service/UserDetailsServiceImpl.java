package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.FirstUserCreatedDto;
import com.nstrange.saasmonolith.dto.FirstUserDto;
import com.nstrange.saasmonolith.entity.TenantRole;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserDetailsServiceImpl implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return null;
    }

    public FirstUserCreatedDto initialSignupUser(FirstUserDto userInfoDto) {
        UUID userId = UUID.randomUUID();
        FirstUserCreatedDto createdDto = new FirstUserCreatedDto();
        createdDto.setUserId(userId);
        createdDto.setEmail(userInfoDto.getEmail());
        createdDto.setFirstName(userInfoDto.getFirstName());
        createdDto.setLastName(userInfoDto.getLastName());
        createdDto.setCompanyName(userInfoDto.getCompanyName());
        createdDto.setTenantRole(TenantRole.TENANT_ADMIN);
        return createdDto;
    }


}
