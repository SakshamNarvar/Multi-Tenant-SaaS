package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InvoiceRepo extends JpaRepository<Invoice, UUID> {
}

