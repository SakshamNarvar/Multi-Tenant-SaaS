package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Invoice;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepo extends JpaRepository<Invoice, UUID> {

    Invoice findInvoiceById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Invoice> findLockedById(UUID id);

    List<Invoice> findInvoicesByCustomer_Tenant_Id(UUID customerTenantId);

    List<Invoice> findInvoicesByCustomer_Id(UUID customerId);
}
