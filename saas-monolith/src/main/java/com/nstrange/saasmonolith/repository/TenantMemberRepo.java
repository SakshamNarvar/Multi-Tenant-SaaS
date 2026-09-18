package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.TenantMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TenantMemberRepo extends JpaRepository<TenantMember, UUID> {

    List<TenantMember> findTenantMembersByTenant_Id(UUID tenantId);

    TenantMember findTenantMemberById(UUID id);

    @Query("SELECT t.tenant.id FROM TenantMember t WHERE t.email = :email")
    UUID extractTenantIdFromEmail(String email);

    boolean existsByEmail(String email);

    TenantMember findTenantMemberByEmail(String email);

    List<TenantMember> findTenantMembersByTenant_IdAndNameContainsIgnoreCase(UUID tenantId, String name);
}