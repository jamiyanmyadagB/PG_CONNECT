package com.pgconnect.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

@Component
@Profile("prod")
public class ProdGuard {

    @Value("${app.auth.demo-otp-enabled:false}")
    private boolean demoOtpEnabled;

    @PostConstruct
    public void check() {
        if (demoOtpEnabled) {
            throw new IllegalStateException("Demo OTP must not be enabled in production profile");
        }
    }
}
