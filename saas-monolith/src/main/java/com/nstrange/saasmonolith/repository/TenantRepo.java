package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TenantRepo extends JpaRepository<Tenant, UUID> {

    boolean existsByName(String name);

    boolean existsByContactEmail(String contactEmail);

    boolean existsByContactNumber(String contactNumber);

    boolean existsByBillingAddress(String billingAddress);

    boolean existsByWebsite(String website);

    boolean existsByEmailDomain(String emailDomain);

    Tenant findTenantById(UUID tenantId);

    List<Tenant> findTenantsByNameContainsIgnoreCase(String name);
}