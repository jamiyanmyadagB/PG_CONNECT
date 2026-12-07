package com.pgconnect.api.auth.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class FailClosedOtpSender implements OtpSender {

    @Override
    public void sendOtp(String email, String otp) {
        throw new UnsupportedOperationException("Email OTP is not configured in production. Configure an email provider.");
    }
}
