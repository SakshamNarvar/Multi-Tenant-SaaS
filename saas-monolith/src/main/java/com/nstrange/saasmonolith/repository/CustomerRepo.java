package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Customer;
import com.nstrange.saasmonolith.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerRepo extends JpaRepository<Customer, UUID> {

//    boolean existsByTenant(Tenant tenant);

    @Query("SELECT c FROM Customer c WHERE c.tenant.id = :tenantId and c.type = 'END_USER'")
    List<Customer> findCustomersByTenant_Id(UUID tenantId);
}