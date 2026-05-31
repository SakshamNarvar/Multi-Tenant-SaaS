package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TenantRepo extends JpaRepository<Tenant, UUID> {
    boolean existsByContactEmail(String contactEmail);

    boolean existsByContactNumber(String contactNumber);

//    boolean existsByLogoUrl(String logoUrl);

    boolean existsByWebsite(String website);

    boolean existsByEmailDomain(String emailDomain);
}
