package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Customer;
import com.nstrange.saasmonolith.entity.CustomerType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepo extends JpaRepository<Customer, UUID> {

    @Query("SELECT c FROM Customer c WHERE c.tenant.id = :tenantId and c.type = 'END_USER'")
    List<Customer> findCustomersByTenant_Id(UUID tenantId);

    List<Customer> findCustomersByType(CustomerType type);

    Customer findCustomerByTenant_IdAndId(UUID tenantId, UUID customerId);

    Customer findCustomerByTenant_IdAndType(UUID tenantId, CustomerType type);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Customer> findLockedByIdAndTenant_IdAndType(UUID id, UUID tenantId, CustomerType type);

    List<Customer> findCustomersByTenant_IdAndNameContainsIgnoreCase(UUID tenantId, String name);
}
