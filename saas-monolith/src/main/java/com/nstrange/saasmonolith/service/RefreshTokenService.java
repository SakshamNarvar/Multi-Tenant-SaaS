package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.entity.RefreshToken;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import com.nstrange.saasmonolith.repository.RefreshTokenRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
public class RefreshTokenService {

    private final RefreshTokenRepo refreshTokenRepository;
    private final AuthUserRepo authUserRepository;

    public RefreshTokenService(RefreshTokenRepo refreshTokenRepository, AuthUserRepo authUserRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.authUserRepository = authUserRepository;
    }

    @Transactional
    public RefreshToken generateRefreshToken(String email) {
        if (!authUserRepository.existsByEmail(email)) {
            log.error("Auth user with email {} does not exist.", email);
            throw new IllegalArgumentException("Auth user with this email does not exist.");
        } else {
            log.info("Creating refresh token for user with email: {}", email);
            AuthUser authUser = authUserRepository.findAuthUserByEmail(email);

            RefreshToken refreshToken = refreshTokenRepository.findRefreshTokenByAuthUser(authUser);
//            refreshTokenRepository.deleteRefreshTokenByAuthUser_Email(authUser.getEmail());
//            refreshTokenRepository.flush();
//            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setAuthUser(authUser);
            refreshToken.setToken(UUID.randomUUID().toString());
            refreshToken.setExpiryDate(Instant.now().plus(7, ChronoUnit.DAYS));
            return refreshTokenRepository.save(refreshToken);
        }
    }
}