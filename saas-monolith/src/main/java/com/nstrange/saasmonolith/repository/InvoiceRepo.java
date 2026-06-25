package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InvoiceRepo extends JpaRepository<Invoice, UUID> {

    Invoice findInvoiceById(UUID id);

    List<Invoice> findInvoicesByCustomer_Tenant_Id(UUID customerTenantId);

    List<Invoice> findInvoicesByCustomer_Id(UUID customerId);
}