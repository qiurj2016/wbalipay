package org.taojing.redirectapp.exception;

public class WeiboAdsException extends Exception {
    private String traceId;
    private Integer errorCode;

    public WeiboAdsException(String message) {
        super(message);
    }

    public WeiboAdsException(String message, String traceId) {
        super(message + " [trace_id: " + traceId + "]");
        this.traceId = traceId;
    }

    public WeiboAdsException(String message, Integer errorCode, String traceId) {
        super(message + " [error_code: " + errorCode + ", trace_id: " + traceId + "]");
        this.errorCode = errorCode;
        this.traceId = traceId;
    }

    // Getters and setters
    public String getTraceId() { return traceId; }
    public Integer getErrorCode() { return errorCode; }
}
