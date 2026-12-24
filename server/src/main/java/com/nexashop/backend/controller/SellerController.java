package com.nexashop.backend.controller;

import com.nexashop.backend.dto.LoginResponse;
import com.nexashop.backend.dto.SellerLoginRequest;
import com.nexashop.backend.dto.SellerRegisterRequest;
import com.nexashop.backend.entity.Seller;
import com.nexashop.backend.service.SellerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Seller verification")
@RestController
@RequestMapping({ "/api/v1/sellers", "/api/sellers" })
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @Operation(summary = "Resend seller verification email")
    @PostMapping("/verification/resend")
    public ResponseEntity<?> resendVerificationEmail(@RequestBody com.nexashop.backend.dto.ApiRequests.ResendVerificationEmailRequest body) {
        String email = body.email();
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", "Email is required"));
        }
        sellerService.resendVerificationEmail(email);
        return ResponseEntity.ok(java.util.Map.of("message", "Verification email resent"));
    }
}
