package com.tracemind.payment.dto.response;

import java.time.Instant;
import java.util.List;

public class ApiErrorResponse {

    private Instant timestamp;
    private int status;
    private String code;
    private String message;
    private List<ErrorDetail> details;
    private String requestId;

    public ApiErrorResponse(
            Instant timestamp,
            int status,
            String code,
            String message,
            List<ErrorDetail> details,
            String requestId
    ) {
        this.timestamp = timestamp;
        this.status = status;
        this.code = code;
        this.message = message;
        this.details = details;
        this.requestId = requestId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public List<ErrorDetail> getDetails() {
        return details;
    }

    public String getRequestId() {
        return requestId;
    }

    public static class ErrorDetail {

        private String field;
        private String issue;

        public ErrorDetail(String field, String issue) {
            this.field = field;
            this.issue = issue;
        }

        public String getField() {
            return field;
        }

        public String getIssue() {
            return issue;
        }
    }
}