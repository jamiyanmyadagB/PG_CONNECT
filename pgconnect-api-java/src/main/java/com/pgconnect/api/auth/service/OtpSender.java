package com.pgconnect.api.auth.service;

public interface OtpSender {
    void sendOtp(String email, String otp);
}
