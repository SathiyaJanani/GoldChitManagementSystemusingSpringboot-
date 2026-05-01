package com.goldchit.service;

import com.goldchit.model.CreditScore;
import com.goldchit.model.GoldSettings;
import com.goldchit.model.Payment;
import com.goldchit.repository.CreditScoreRepository;
import com.goldchit.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private CreditScoreRepository creditScoreRepository;

    @Autowired
    private GoldSettingsService goldSettingsService;

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPaymentsByCustomer(String customerId) {
        return paymentRepository.findByCustomerId(customerId);
    }

    public List<Payment> getPaymentsByCustomerAndScheme(String customerId, String schemeId) {
        return paymentRepository.findByCustomerIdAndSchemeId(customerId, schemeId);
    }

    public Double getTotalPaid(String customerId) {
        Double total = paymentRepository.getTotalPaidByCustomer(customerId);
        return total != null ? total : 0.0;
    }

    public Payment makePayment(Payment payment) {
        int points = calculateCreditPoints(payment.getPaymentDate());
        payment.setCreditPointsEarned(points);
        payment.setPaymentStatus("SUCCESSFUL");

        // ✅ Save original amount
        double originalAmount = payment.getPaymentAmount() != null ? payment.getPaymentAmount() : 0;
        payment.setOriginalAmount(originalAmount);

        // ✅ Get officer-set penalty rate
        GoldSettings settings = goldSettingsService.getLatestSettings();
        double penaltyRatePerDay = settings.getPenaltyRatePerDay() != null ? settings.getPenaltyRatePerDay() : 10.0;

        // ✅ Calculate late days using join date
        int lateDays = calculateLateDays(payment.getPaymentDate(), payment.getJoinDate());
        payment.setLateDays(lateDays);

        // ✅ Calculate penalty using officer rate
        double penalty = lateDays * penaltyRatePerDay;
        payment.setPenaltyAmount(penalty);

        // ✅ Deduct penalty from payment amount
        if (penalty > 0) {
            double netAmount = Math.max(0, originalAmount - penalty);
            payment.setPaymentAmount(netAmount);
        }

        Payment saved = paymentRepository.save(payment);
        updateCreditScore(payment.getCustomerId(), payment.getCustomerName(), points, payment.getPaymentDate());
        return saved;
    }

    // ✅ Calculate late days from join date + 30 days
    private int calculateLateDays(String paymentDateStr, String joinDateStr) {
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalDate paymentDate = LocalDate.parse(paymentDateStr, fmt);

            if (joinDateStr != null && !joinDateStr.isEmpty()) {
                LocalDate joinDate = LocalDate.parse(joinDateStr, fmt);
                LocalDate deadline = joinDate.plusDays(30);

                if (!paymentDate.isAfter(deadline)) {
                    return 0; // Within 30 days — no penalty
                }

                return (int) ChronoUnit.DAYS.between(deadline, paymentDate);
            }

            // No join date — use 25th of month rule
            int day = paymentDate.getDayOfMonth();
            return day > 25 ? day - 25 : 0;

        } catch (Exception e) {
            return 0;
        }
    }

    private int calculateCreditPoints(String paymentDateStr) {
        try {
            LocalDate paymentDate = LocalDate.parse(paymentDateStr, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            int day = paymentDate.getDayOfMonth();
            if (day <= 5) return 50;
            else if (day <= 10) return 25;
            else if (day <= 15) return 10;
            else if (day <= 20) return 5;
            else if (day <= 25) return 0;
            else return -10;
        } catch (Exception e) {
            return 0;
        }
    }

    private void updateCreditScore(String customerId, String customerName, int points, String paymentDate) {
        Optional<CreditScore> optCredit = creditScoreRepository.findById(customerId);
        CreditScore credit;
        if (optCredit.isPresent()) {
            credit = optCredit.get();
        } else {
            credit = new CreditScore();
            credit.setCustomerId(customerId);
            credit.setCustomerName(customerName);
            credit.setCreditScore(700);
            credit.setCreditPoints(0);
            credit.setRedeemedPoints(0);
            credit.setTotalPayments(0);
            credit.setLatePayments(0);
        }

        int newPoints = Math.max(0, credit.getCreditPoints() + points);
        credit.setCreditPoints(newPoints);
        credit.setTotalPayments(credit.getTotalPayments() + 1);

        try {
            LocalDate date = LocalDate.parse(paymentDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            if (date.getDayOfMonth() > 20) {
                credit.setLatePayments(credit.getLatePayments() + 1);
            }
        } catch (Exception ignored) {}

        int total = credit.getTotalPayments();
        int late = credit.getLatePayments();
        if (total > 0) {
            double onTime = ((total - late) * 100.0) / total;
            if (onTime >= 95) { credit.setCreditScore(900); credit.setRating("⭐⭐⭐⭐⭐"); }
            else if (onTime >= 85) { credit.setCreditScore(800); credit.setRating("⭐⭐⭐⭐"); }
            else if (onTime >= 70) { credit.setCreditScore(700); credit.setRating("⭐⭐⭐"); }
            else if (onTime >= 50) { credit.setCreditScore(600); credit.setRating("⭐⭐"); }
            else { credit.setCreditScore(500); credit.setRating("⭐"); }
        }

        credit.setLastUpdated(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        creditScoreRepository.save(credit);
    }

    public Long getInstallmentCount(String customerId, String schemeId) {
        return paymentRepository.countPaymentsByCustomerAndScheme(customerId, schemeId);
    }
}