package com.goldchit.repository;

import com.goldchit.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByCustomerId(String customerId);
    List<Payment> findBySchemeId(String schemeId);
    List<Payment> findByCustomerIdAndSchemeId(String customerId, String schemeId);

    @Query("SELECT SUM(p.paymentAmount) FROM Payment p WHERE p.customerId = ?1")
    Double getTotalPaidByCustomer(String customerId);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.customerId = ?1 AND p.schemeId = ?2")
    Long countPaymentsByCustomerAndScheme(String customerId, String schemeId);
}
