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

    private static final int REFRESH_TOKEN_EXPIRATION_DAYS = 7;

//    @Transactional
//    public RefreshToken generateRefreshToken(String email) {
//        if (!authUserRepository.existsByEmail(email)) {
//            log.error("Auth user with email {} does not exist.", email);
//            throw new IllegalArgumentException("Auth user with this email does not exist.");
//        } else {
//            log.info("Creating refresh token for user with email: {}", email);
//            AuthUser authUser = authUserRepository.findAuthUserByEmail(email);
//
//            RefreshToken refreshToken = refreshTokenRepository.findRefreshTokenByAuthUser(authUser);
//
//            if (refreshToken != null) {
//                refreshToken.setAuthUser(authUser);
//                refreshToken.setToken(UUID.randomUUID());
//                refreshToken.setExpiryDate(Instant.now().plus(REFRESH_TOKEN_EXPIRATION_DAYS, ChronoUnit.DAYS));
//                return refreshTokenRepository.save(refreshToken);
//            } else {
//                refreshToken = new RefreshToken();
//                refreshToken.setAuthUser(authUser);
//                refreshToken.setToken(UUID.randomUUID());
//                refreshToken.setExpiryDate(Instant.now().plus(REFRESH_TOKEN_EXPIRATION_DAYS, ChronoUnit.DAYS));
//                return refreshTokenRepository.save(refreshToken);
//            }
//        }
//    }

    @Transactional
    public RefreshToken generateRefreshToken(String email) {
        if (!authUserRepository.existsByEmail(email)) {
            log.error("Auth user with email {} does not exist.", email);
            throw new IllegalArgumentException("Auth user with this email does not exist.");
        }
        log.info("Creating refresh token for user with email: {}", email);
        AuthUser authUser = authUserRepository.findAuthUserByEmail(email);

        RefreshToken refreshToken = refreshTokenRepository.findRefreshTokenByAuthUser(authUser);

        if (refreshToken == null) refreshToken = new RefreshToken();
        refreshToken.setAuthUser(authUser);
        refreshToken.setToken(UUID.randomUUID());
        refreshToken.setExpiryDate(Instant.now().plus(REFRESH_TOKEN_EXPIRATION_DAYS, ChronoUnit.DAYS));

        log.info("Successfully created a refresh token for AuthUser with email: {}", authUser.getEmail());
        return refreshTokenRepository.save(refreshToken);
    }

    public Boolean isExpired(RefreshToken token) {
        return token.getExpiryDate().compareTo(Instant.now()) < 0;
    }
}