package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Integer> {

    RefreshToken findRefreshTokenByAuthUser(AuthUser authUser);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.token = :token")
    RefreshToken findRefreshToken(UUID token);

    boolean existsRefreshTokenByToken(UUID token);
}