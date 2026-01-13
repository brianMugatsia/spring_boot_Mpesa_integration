package com.hostel.payment_service.controller;

import com.hostel.payment_service.entity.Payment;
import com.hostel.payment_service.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final WebClient webClient;

    // Replace these with your sandbox credentials
    private final String CONSUMER_KEY = "<YOUR_CONSUMER_KEY>";
    private final String CONSUMER_SECRET = "<YOUR_CONSUMER_SECRET>";
    private final String SHORTCODE = "<YOUR_SHORTCODE>";
    private final String PASSKEY = "<YOUR_PASSKEY>";
    private final String CALLBACK_URL = "https://yourdomain.com/api/payments/callback";

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
        this.webClient = WebClient.builder()
                .baseUrl("https://sandbox.safaricom.co.ke")
                .build();
    }

    @PostMapping("/stkpush")
    public ResponseEntity<Map<String, String>> stkPush(@RequestBody Payment payment) {
        // 1. Save as PENDING
        Payment savedPayment = paymentService.initiatePayment(payment);

        // 2. Generate STK Push payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("BusinessShortCode", SHORTCODE);
        payload.put("Password", PASSKEY); // Normally you generate base64(shortcode+passkey+timestamp)
        payload.put("Timestamp", "20260113121010"); // Example timestamp
        payload.put("TransactionType", "CustomerPayBillOnline");
        payload.put("Amount", payment.getAmount());
        payload.put("PartyA", payment.getUserId()); // Customer phone number
        payload.put("PartyB", SHORTCODE);
        payload.put("PhoneNumber", payment.getUserId()); // Customer phone number
        payload.put("CallBackURL", CALLBACK_URL);
        payload.put("AccountReference", "Booking" + payment.getBookingId());
        payload.put("TransactionDesc", "Payment for booking");

        // 3. Call Safaricom STK Push API (simplified example)
        webClient.post()
                .uri("/mpesa/stkpush/v1/processrequest")
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(System.out::println);

        Map<String, String> response = new HashMap<>();
        response.put("message", "STK Push initiated");
        response.put("paymentId", savedPayment.getId().toString());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/callback")
    public ResponseEntity<String> paymentCallback(@RequestBody Map<String, Object> callbackData) {
        // Safaricom sends payment confirmation here
        // Extract paymentId, status, transactionId from callbackData
        // Then call paymentService.updatePaymentStatus(paymentId, status, transactionId)
        System.out.println("Received callback: " + callbackData);
        return ResponseEntity.ok("Callback received");
    }

    @GetMapping("/user/{userId}")
    public List<Payment> getPaymentsByUser(@PathVariable Long userId) {
        return paymentService.getPaymentsByUser(userId);
    }

    @GetMapping("/booking/{bookingId}")
    public List<Payment> getPaymentsByBooking(@PathVariable Long bookingId) {
        return paymentService.getPaymentsByBooking(bookingId);
    }
}
