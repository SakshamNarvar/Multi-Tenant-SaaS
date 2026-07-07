package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Integer> {

//    @Modifying
//    void deleteRefreshTokenByAuthUser_Email(String authUserEmail);

    RefreshToken findRefreshTokenByAuthUser(AuthUser authUser);
}
