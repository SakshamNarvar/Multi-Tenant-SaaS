package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Plan;
import com.nstrange.saasmonolith.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlanRepo extends JpaRepository<Plan, UUID> {

    List<Plan> findByTenant(Tenant tenant);

    Plan findPlanByTenantAndId(Tenant tenant, UUID id);
}
