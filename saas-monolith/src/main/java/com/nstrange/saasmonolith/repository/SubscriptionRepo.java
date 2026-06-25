package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.CustomerType;
import com.nstrange.saasmonolith.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubscriptionRepo extends JpaRepository<Subscription, UUID> {

    List<Subscription> findSubscriptionsByCustomer_Type(CustomerType customerType);

    List<Subscription> findSubscriptionsByCustomer_Tenant_Id(UUID customerTenantId);
}