package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentRepo extends JpaRepository<Payment, UUID> {
}

