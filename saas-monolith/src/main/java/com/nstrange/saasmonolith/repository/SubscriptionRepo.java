package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.CustomerType;
import com.nstrange.saasmonolith.entity.Subscription;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepo extends JpaRepository<Subscription, UUID> {

    List<Subscription> findSubscriptionsByCustomer_Type(CustomerType customerType);

    List<Subscription> findSubscriptionsByCustomer_Tenant_Id(UUID customerTenantId);

    Optional<Subscription> findByIdAndCustomer_Tenant_Id(UUID id, UUID tenantId);

    boolean existsByCustomer_IdAndPlan_IdAndStatusIn(UUID customerId, UUID planId,
                                                     Collection<SubscriptionStatus> statuses);

    Subscription findByCustomer_IdAndStatusIn(UUID customerId, Collection<SubscriptionStatus> statuses);
}
