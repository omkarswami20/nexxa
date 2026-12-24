package com.nexashop.backend.controller;

import com.nexashop.backend.dto.CustomerLoginRequest;
import com.nexashop.backend.dto.CustomerRegisterRequest;
import com.nexashop.backend.dto.LoginResponse;
import com.nexashop.backend.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Customer OTP and password")
@RestController
@RequestMapping({ "/api/v1/customers", "/api/customers" })
public class CustomerAuthController {

    private final CustomerService customerService;

    public CustomerAuthController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(summary = "Verify customer email OTP")
    @PostMapping("/otp/verify-email")
    public ResponseEntity<?> verifyEmailOtp(@RequestBody com.nexashop.backend.dto.ApiRequests.VerifyEmailOtpRequest body) {
        String email = body.email();
        String otp = body.otp();
        boolean ok = customerService.verifyEmailOtp(email, otp);
        return ok ? ResponseEntity.ok(Map.of("valid", true))
                : ResponseEntity.badRequest().body(Map.of("valid", false, "message", "Invalid or expired OTP"));
    }

    @Operation(summary = "Verify customer mobile OTP")
    @PostMapping("/otp/verify-mobile")
    public ResponseEntity<?> verifyMobileOtp(@RequestBody com.nexashop.backend.dto.ApiRequests.VerifyMobileOtpRequest body) {
        String mobile = body.mobile();
        String otp = body.otp();
        boolean ok = customerService.verifyMobileOtp(mobile, otp);
        return ok ? ResponseEntity.ok(Map.of("valid", true))
                : ResponseEntity.badRequest().body(Map.of("valid", false, "message", "Invalid or expired OTP"));
    }

    @Operation(summary = "Request forgot password OTP by email")
    @PostMapping("/forgot-password/request")
    public ResponseEntity<?> forgotPasswordRequest(@RequestBody com.nexashop.backend.dto.ApiRequests.ForgotPasswordRequestRequest body) {
        String email = body.email();
        customerService.requestForgotPassword(email);
        return ResponseEntity.ok(Map.of("message", "OTP sent"));
    }

    @Operation(summary = "Verify forgot password OTP and set new password")
    @PostMapping("/forgot-password/verify")
    public ResponseEntity<?> forgotPasswordVerify(@RequestBody com.nexashop.backend.dto.ApiRequests.ForgotPasswordVerifyRequest body) {
        String email = body.email();
        String otp = body.otp();
        String newPassword = body.newPassword();
        boolean ok = customerService.verifyForgotPassword(email, otp, newPassword);
        return ok ? ResponseEntity.ok(Map.of("message", "Password updated"))
                : ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP"));
    }

    @Operation(summary = "Resend OTP")
    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody com.nexashop.backend.dto.ApiRequests.ResendOtpRequest body) {
        String identifier = body.identifier();
        String type = body.type(); // "email" or "mobile"
        if (identifier == null || type == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Identifier and type are required"));
        }
        try {
            customerService.resendOtp(identifier, type);
            return ResponseEntity.ok(Map.of("message", "OTP sent successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
