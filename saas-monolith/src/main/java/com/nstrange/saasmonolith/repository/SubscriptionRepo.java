package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubscriptionRepo extends JpaRepository<Subscription, UUID> {
}
