package org.strongswan.android.data.models.fineteq;

import com.google.gson.annotations.SerializedName;

/**
 * Response model for /SK_authentication_finish endpoint
 * Contains server's encrypted response and status
 */
public class AuthenticationFinishResponse {
    
    @SerializedName("rDsClientResponse")
    private byte[] rDsClientResponse;
    
    @SerializedName("statusCode")
    private int statusCode;
    
    @SerializedName("statusMessage")
    private String statusMessage;
    
    // Constructors
    public AuthenticationFinishResponse() {}
    
    public AuthenticationFinishResponse(byte[] rDsClientResponse, int statusCode, String statusMessage) {
        this.rDsClientResponse = rDsClientResponse;
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
    }
    
    // Getters and Setters
    public byte[] getRDsClientResponse() { return rDsClientResponse; }
    public void setRDsClientResponse(byte[] rDsClientResponse) { this.rDsClientResponse = rDsClientResponse; }
    
    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
    
    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
    
    public boolean isSuccess() {
        return statusCode == 0;
    }
    
    @Override
    public String toString() {
        return "AuthenticationFinishResponse{" +
                "statusCode=" + statusCode +
                ", statusMessage='" + statusMessage + '\'' +
                '}';
    }
}
