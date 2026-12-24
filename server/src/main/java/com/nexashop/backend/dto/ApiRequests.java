package com.nexashop.backend.dto;

/** JSON bodies of the small endpoints. Field names are the JSON keys. */
public final class ApiRequests {

    private ApiRequests() {
    }

    public record ChangePasswordRequest(String oldPassword, String newPassword) {
    }

    public record ForgotPasswordRequestRequest(String email) {
    }

    public record ForgotPasswordVerifyRequest(String email, String otp, String newPassword) {
    }

    public record ResendOtpRequest(String identifier, String type) {
    }

    public record ResendVerificationEmailRequest(String email) {
    }

    public record SendMobileOtpRequest(String mobile, String identifier) {
    }

    public record SetItemQuantityRequest(Long productId, Integer quantity) {
    }

    public record UpdateProfileRequest(String name, String mobile) {
    }

    public record UpdateSellerOrderItemStatusRequest(String status) {
    }

    public record VerifyEmailOtpRequest(String email, String otp) {
    }

    public record VerifyMobileOtpRequest(String mobile, String otp) {
    }
}
