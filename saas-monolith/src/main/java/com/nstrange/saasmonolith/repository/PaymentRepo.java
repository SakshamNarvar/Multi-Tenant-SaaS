package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepo extends JpaRepository<Payment, UUID> {

    Payment findPaymentByRazorpayOrderId(String razorpayOrderId);

    Optional<Payment> findFirstByInvoice_IdAndRazorpayOrderIdIsNotNullOrderByProcessedAtDesc(UUID invoiceId);

    @Query("select p.invoice.id from Payment p where p.id = :paymentId")
    Optional<UUID> findInvoiceIdByPaymentId(UUID paymentId);

    Optional<Payment> findByIdAndInvoice_Customer_Tenant_Id(UUID id, UUID tenantId);

}
