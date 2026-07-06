package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.entity.RefreshToken;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import com.nstrange.saasmonolith.repository.RefreshTokenRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepo refreshTokenRepository;
    private final AuthUserRepo authUserRepository;

    public RefreshTokenService(RefreshTokenRepo refreshTokenRepository, AuthUserRepo authUserRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.authUserRepository = authUserRepository;
    }

    @Transactional
    public RefreshToken createRefreshToken(String email) {
        if (!authUserRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Auth user with this email does not exist.");
        } else {
            AuthUser authUser = authUserRepository.findAuthUserByEmail(email);

            refreshTokenRepository.deleteRefreshTokenByAuthUser_Email(authUser.getEmail());
            refreshTokenRepository.flush();
            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setAuthUser(authUser);
            refreshToken.setToken(UUID.randomUUID().toString());
            refreshToken.setExpiryDate(Instant.now().plusMillis(1000L * 60 * 60 * 24 * 7)); // 1000 (ms) * 60 (s) * 60 (m) * 24 (h) * 7 (d)
            return refreshTokenRepository.save(refreshToken);
        }
    }
}
