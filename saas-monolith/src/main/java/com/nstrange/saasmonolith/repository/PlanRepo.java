package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Plan;
import com.nstrange.saasmonolith.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface PlanRepo extends JpaRepository<Plan, UUID> {

    @Query("SELECT p FROM Plan p WHERE p.tenant.id = :tenantId AND p.isArchived = false")
    List<Plan> findPlansByTenant_Id(UUID tenantId);

    @Query("SELECT p FROM Plan p WHERE p.tenant IS NULL AND p.isArchived = false")
    List<Plan> findPlatformPlans();

    @Query("SELECT p FROM Plan p WHERE p.tenant IS NULL")
    List<Plan> findPlatformPlansAll();

    @Query("SELECT p FROM Plan p WHERE p.tenant = :tenant AND p.id = :id")
    Plan findPlanByTenantAndId(Tenant tenant, UUID id);

    @Query("SELECT p FROM Plan p WHERE p.tenant.id = :tenantId AND p.isArchived = true")
    List<Plan> findPlansByTenant_IdAndIsArchivedTrue(UUID tenantId);
}