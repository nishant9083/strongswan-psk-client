package org.strongswan.android.logic.fineteq.manager;

import org.strongswan.android.logic.fineteq.FinteQApiConstants;
import android.util.Log;

/**
 * FinteQErrorHandler
 * Centralizes error handling and provides user-friendly error messages
 */
public class FinteQErrorHandler {
    
    private static final String TAG = "FinteQErrorHandler";
    
    /**
     * Error information holder
     */
    public static class ErrorInfo {
        public final int errorCode;
        public final String message;
        public final String userMessage;
        public final boolean isRetryable;
        
        public ErrorInfo(int errorCode, String message, String userMessage, boolean isRetryable) {
            this.errorCode = errorCode;
            this.message = message;
            this.userMessage = userMessage;
            this.isRetryable = isRetryable;
        }
        
        @Override
        public String toString() {
            return "ErrorInfo{" +
                    "code=" + errorCode +
                    ", msg='" + message + '\'' +
                    ", user='" + userMessage + '\'' +
                    ", retry=" + isRetryable +
                    '}';
        }
    }
    
    /**
     * Get error information from error code
     */
    public static ErrorInfo getErrorInfo(int errorCode) {
        switch (errorCode) {
            case FinteQApiConstants.ERROR_CODE_SUCCESS:
                return new ErrorInfo(0, "Success", "Operation successful", false);
            
            case FinteQApiConstants.ERROR_CODE_API_FAILED:
                return new ErrorInfo(
                        errorCode,
                        "API failed",
                        "VPN setup failed. Please try again.",
                        true
                );
            
            case FinteQApiConstants.ERROR_CODE_SERVER_CERT_MISMATCH:
                return new ErrorInfo(
                        errorCode,
                        "Server certificate mismatch",
                        "Server certificate validation failed. Please contact support.",
                        false
                );
            
            case FinteQApiConstants.ERROR_CODE_DATA_MISMATCH:
                return new ErrorInfo(
                        errorCode,
                        "Data mismatch",
                        "Data validation failed. Please try again.",
                        true
                );
            
            case FinteQApiConstants.ERROR_CODE_CLIENT_PUBLIC_KEY_MISSING:
                return new ErrorInfo(
                        errorCode,
                        "Client public key missing",
                        "Certificate error. Please check your device.",
                        false
                );
            
            case FinteQApiConstants.ERROR_CODE_CLIENT_DATA_NULL:
                return new ErrorInfo(
                        errorCode,
                        "Client data is null",
                        "Invalid request. Please try again.",
                        true
                );
            
            case FinteQApiConstants.ERROR_CODE_TOKEN_HANDLE_NOT_MATCHED:
                return new ErrorInfo(
                        errorCode,
                        "Token handle not matched",
                        "Session expired. Please start over.",
                        true
                );
            
            case FinteQApiConstants.ERROR_CODE_INTERNAL_SERVER_ERROR:
                return new ErrorInfo(
                        errorCode,
                        "Internal server error",
                        "Server error. Please try again later.",
                        true
                );
            
            default:
                return new ErrorInfo(
                        errorCode,
                        "Unknown error",
                        "An unknown error occurred. Please try again.",
                        true
                );
        }
    }
    
    /**
     * Log error with appropriate level
     */
    public static void logError(int errorCode, String context) {
        ErrorInfo info = getErrorInfo(errorCode);
            Log.e(TAG, "Error in " + context + ": " + info.message + " (code: " + errorCode + ")");
    }
    
    /**
     * Check if error is retryable
     */
    public static boolean isRetryable(int errorCode) {
        return getErrorInfo(errorCode).isRetryable;
    }
    
    /**
     * Get user-friendly error message
     */
    public static String getUserMessage(int errorCode) {
        return getErrorInfo(errorCode).userMessage;
    }
}
