package com.pgconnect.api.common;

import java.util.List;

/**
 * Consistent error body for every failed request (AGENTS.md section 5):
 * {@code {"error":{"code":"...","message":"...","details":[...],"traceId":"..."}}}.
 * Never contains stack traces or ids of other tenants.
 */
public record ApiErrorBody(ErrorDetail error) {

    public record ErrorDetail(String code, String message, List<String> details, String traceId) {

        public static ErrorDetail of(String code, String message, List<String> details, String traceId) {
            return new ErrorDetail(code, message, details == null ? List.of() : List.copyOf(details), traceId);
        }
    }

    public static ApiErrorBody of(String code, String message, List<String> details, String traceId) {
        return new ApiErrorBody(ErrorDetail.of(code, message, details, traceId));
    }
}
