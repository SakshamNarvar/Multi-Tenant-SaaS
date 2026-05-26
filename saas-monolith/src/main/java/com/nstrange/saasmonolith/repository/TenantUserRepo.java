package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.TenantUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TenantUserRepo extends JpaRepository<TenantUser, UUID> {
}

