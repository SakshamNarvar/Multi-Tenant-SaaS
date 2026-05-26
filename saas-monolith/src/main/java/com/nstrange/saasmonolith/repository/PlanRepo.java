package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PlanRepo extends JpaRepository<Plan, UUID> {
}
