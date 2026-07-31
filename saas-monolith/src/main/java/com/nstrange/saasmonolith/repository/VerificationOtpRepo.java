package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.VerificationOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerificationOtpRepo extends JpaRepository<VerificationOtp, Integer> {

    boolean existsByEmail(String email);

    Optional<VerificationOtp> findByEmail(String email);

    VerificationOtp findVerificationOtpByEmail(String email);
}