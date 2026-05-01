package com.goldchit.controller;

import com.goldchit.model.*;
import com.goldchit.repository.CreditScoreRepository;
import com.goldchit.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class GoldChitController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private SchemeService schemeService;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private GoldSettingsService goldSettingsService;
    @Autowired
    private CreditScoreRepository creditScoreRepository;

    // ===== HEALTH CHECK =====
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> res = new HashMap<>();
        res.put("status", "UP");
        res.put("message", "Gold Chit Management System is running");
        return ResponseEntity.ok(res);
    }

    // ===== CUSTOMER APIs =====
    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/customers/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable String id) {
        return customerService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/customers/register")
    public ResponseEntity<?> registerCustomer(@RequestBody Customer customer) {
        try {
            if (customerService.usernameExists(customer.getUsername())) {
                Map<String, String> err = new HashMap<>();
                err.put("error", "Username already exists");
                return ResponseEntity.badRequest().body(err);
            }
            Customer saved = customerService.registerCustomer(customer);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @PostMapping("/customers/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        Optional<Customer> customer = customerService.login(
                credentials.get("username"), credentials.get("password"));
        if (customer.isPresent()) {
            return ResponseEntity.ok(customer.get());
        }
        Map<String, String> err = new HashMap<>();
        err.put("error", "Invalid username or password");
        return ResponseEntity.status(401).body(err);
    }

    @PutMapping("/customers/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable String id, @RequestBody Customer customer) {
        customer.setCustomerId(id);
        return ResponseEntity.ok(customerService.updateCustomer(customer));
    }

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<Map<String, String>> deleteCustomer(@PathVariable String id) {
        customerService.deleteCustomer(id);
        Map<String, String> res = new HashMap<>();
        res.put("message", "Customer deleted successfully");
        return ResponseEntity.ok(res);
    }

    // ===== SCHEME APIs =====
    @GetMapping("/schemes")
    public ResponseEntity<List<Scheme>> getAllSchemes() {
        return ResponseEntity.ok(schemeService.getAllSchemes());
    }

    @GetMapping("/schemes/active")
    public ResponseEntity<List<Scheme>> getActiveSchemes() {
        return ResponseEntity.ok(schemeService.getActiveSchemes());
    }

    @GetMapping("/schemes/{id}")
    public ResponseEntity<?> getScheme(@PathVariable String id) {
        return schemeService.getSchemeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/schemes")
    public ResponseEntity<Scheme> createScheme(@RequestBody Scheme scheme) {
        return ResponseEntity.ok(schemeService.createScheme(scheme));
    }

    @PutMapping("/schemes/{id}")
    public ResponseEntity<Scheme> updateScheme(@PathVariable String id, @RequestBody Scheme scheme) {
        scheme.setSchemeId(id);
        return ResponseEntity.ok(schemeService.updateScheme(scheme));
    }

    @PutMapping("/schemes/{id}/status")
    public ResponseEntity<?> updateSchemeStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
        try {
            Scheme updated = schemeService.activateDeactivate(id, body.get("status"), body.get("reason"));
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @DeleteMapping("/schemes/{id}")
    public ResponseEntity<Map<String, String>> deleteScheme(@PathVariable String id) {
        schemeService.deleteScheme(id);
        Map<String, String> res = new HashMap<>();
        res.put("message", "Scheme deleted successfully");
        return ResponseEntity.ok(res);
    }

    // ===== PAYMENT APIs =====
    @GetMapping("/payments")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/payments/customer/{customerId}")
    public ResponseEntity<List<Payment>> getPaymentsByCustomer(@PathVariable String customerId) {
        return ResponseEntity.ok(paymentService.getPaymentsByCustomer(customerId));
    }

    @GetMapping("/payments/customer/{customerId}/total")
    public ResponseEntity<Map<String, Double>> getTotalPaid(@PathVariable String customerId) {
        Map<String, Double> res = new HashMap<>();
        res.put("totalPaid", paymentService.getTotalPaid(customerId));
        return ResponseEntity.ok(res);
    }

    @GetMapping("/payments/customer/{customerId}/scheme/{schemeId}/count")
    public ResponseEntity<Map<String, Long>> getInstallmentCount(
            @PathVariable String customerId, @PathVariable String schemeId) {
        Map<String, Long> res = new HashMap<>();
        res.put("count", paymentService.getInstallmentCount(customerId, schemeId));
        return ResponseEntity.ok(res);
    }

    @PostMapping("/payments")
    public ResponseEntity<Payment> makePayment(@RequestBody Payment payment) {
        return ResponseEntity.ok(paymentService.makePayment(payment));
    }

    // ===== GOLD SETTINGS APIs =====
    @GetMapping("/gold-settings")
    public ResponseEntity<GoldSettings> getGoldSettings() {
        return ResponseEntity.ok(goldSettingsService.getLatestSettings());
    }

    @PostMapping("/gold-settings")
    public ResponseEntity<GoldSettings> updateGoldSettings(@RequestBody GoldSettings settings) {
        return ResponseEntity.ok(goldSettingsService.updateSettings(settings));
    }

    @GetMapping("/gold-settings/history")
    public ResponseEntity<List<GoldSettings>> getGoldHistory() {
        return ResponseEntity.ok(goldSettingsService.getHistory());
    }

    // ===== CREDIT SCORE APIs =====
    @GetMapping("/credit-scores")
    public ResponseEntity<List<CreditScore>> getAllCreditScores() {
        return ResponseEntity.ok(creditScoreRepository.findAll());
    }

    @GetMapping("/credit-scores/{customerId}")
    public ResponseEntity<?> getCreditScore(@PathVariable String customerId) {
        return creditScoreRepository.findById(customerId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ===== PDF RECEIPT API =====
    @GetMapping("/payments/{paymentId}/receipt")
    public void downloadReceipt(@PathVariable Long paymentId, jakarta.servlet.http.HttpServletResponse response)
            throws Exception {
        Payment payment = paymentService.getAllPayments().stream()
                .filter(p -> p.getId().equals(paymentId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        Optional<Scheme> schemeOpt = schemeService
                .getSchemeById(payment.getSchemeId() != null ? payment.getSchemeId() : "");
        GoldSettings gold = goldSettingsService.getLatestSettings();

        double amount = payment.getPaymentAmount() != null ? payment.getPaymentAmount() : 0;
        double goldRate = gold.getGoldRatePerGram() != null ? gold.getGoldRatePerGram() : 5000;
        double makingCharge = gold.getMakingChargePercentage() != null ? gold.getMakingChargePercentage() : 2.5;
        double meltingLoss = gold.getMeltingLossPercentage() != null ? gold.getMeltingLossPercentage() : 1.0;
        double effectiveRate = goldRate * (1 + makingCharge / 100 + meltingLoss / 100);
        double goldWeight = amount / effectiveRate;

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=receipt_" + paymentId + ".pdf");

        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
        com.itextpdf.text.pdf.PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 20, com.itextpdf.text.Font.BOLD);
        com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD);
        com.itextpdf.text.Font normalFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 11);
        com.itextpdf.text.Font smallFont = new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 9);

        com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph(
                "GOLD CHIT MANAGEMENT SYSTEM", titleFont);
        title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        document.add(title);

        com.itextpdf.text.Paragraph subtitle = new com.itextpdf.text.Paragraph(
                "Gold Purchase Receipt", headerFont);
        subtitle.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        document.add(subtitle);

        document.add(new com.itextpdf.text.Paragraph(" "));
        document.add(new com.itextpdf.text.Chunk(new com.itextpdf.text.pdf.draw.LineSeparator()));
        document.add(new com.itextpdf.text.Paragraph(" "));

        com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(2);
        table.setWidthPercentage(100);

        java.util.function.BiConsumer<String, String> addRow = (key, value) -> {
            com.itextpdf.text.pdf.PdfPCell keyCell = new com.itextpdf.text.pdf.PdfPCell(
                    new com.itextpdf.text.Phrase(key, headerFont));
            keyCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            keyCell.setPadding(6);
            com.itextpdf.text.pdf.PdfPCell valCell = new com.itextpdf.text.pdf.PdfPCell(
                    new com.itextpdf.text.Phrase(value, normalFont));
            valCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            valCell.setPadding(6);
            table.addCell(keyCell);
            table.addCell(valCell);
        };

        addRow.accept("Receipt No:", "RCP-" + paymentId);
        addRow.accept("Payment Date:", payment.getPaymentDate() != null ? payment.getPaymentDate() : "N/A");
        addRow.accept("Customer ID:", payment.getCustomerId() != null ? payment.getCustomerId() : "N/A");
        addRow.accept("Customer Name:", payment.getCustomerName() != null ? payment.getCustomerName() : "N/A");
        addRow.accept("Scheme ID:", payment.getSchemeId() != null ? payment.getSchemeId() : "N/A");
        addRow.accept("Scheme Name:", schemeOpt.map(Scheme::getSchemeName).orElse("N/A"));
        addRow.accept("Payment Method:", payment.getPaymentMethod() != null ? payment.getPaymentMethod() : "N/A");
        addRow.accept("Amount Paid:", "Rs. " + String.format("%.2f", amount));
        double originalAmt = payment.getOriginalAmount() != null ? payment.getOriginalAmount() : amount;
int lateDays = payment.getLateDays() != null ? payment.getLateDays() : 0;
addRow.accept("Original Amount:", "Rs. " + String.format("%.2f", originalAmt));
addRow.accept("Late Days:", lateDays > 0 ? lateDays + " days" : "On Time ✅");
addRow.accept("Penalty Amount:", "Rs. " + String.format("%.2f", payment.getPenaltyAmount() != null ? payment.getPenaltyAmount() : 0));
addRow.accept("Net Amount Paid:", "Rs. " + String.format("%.2f", amount));
        addRow.accept("Gold Rate (per gram):", "Rs. " + String.format("%.2f", goldRate));
        addRow.accept("Making Charge:", makingCharge + "%");
        addRow.accept("Melting Loss:", meltingLoss + "%");
        addRow.accept("Gold Weight Purchased:", String.format("%.4f", goldWeight) + " grams");
        addRow.accept("Credit Points Earned:", String.valueOf(payment.getCreditPointsEarned()));
        addRow.accept("Payment Status:", payment.getPaymentStatus() != null ? payment.getPaymentStatus() : "N/A");

        document.add(table);
        document.add(new com.itextpdf.text.Paragraph(" "));
        document.add(new com.itextpdf.text.Chunk(new com.itextpdf.text.pdf.draw.LineSeparator()));
        document.add(new com.itextpdf.text.Paragraph(" "));

        com.itextpdf.text.Paragraph footer = new com.itextpdf.text.Paragraph(
                "Thank you for your payment! This is a system generated receipt.", smallFont);
        footer.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }

    // ===== DASHBOARD SUMMARY API =====
    @GetMapping("/dashboard/summary")
    public ResponseEntity<Map<String, Object>> getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCustomers", customerService.getAllCustomers().size());
        summary.put("totalSchemes", schemeService.getAllSchemes().size());
        summary.put("activeSchemes", schemeService.getActiveSchemes().size());
        summary.put("totalPayments", paymentService.getAllPayments().size());
        summary.put("goldSettings", goldSettingsService.getLatestSettings());

        double totalCollection = paymentService.getAllPayments().stream()
                .mapToDouble(p -> p.getPaymentAmount() != null ? p.getPaymentAmount() : 0)
                .sum();
        summary.put("totalCollection", totalCollection);

        return ResponseEntity.ok(summary);
    }
}