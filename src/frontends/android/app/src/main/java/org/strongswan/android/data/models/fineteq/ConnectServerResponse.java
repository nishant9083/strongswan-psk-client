package org.strongswan.android.data.models.fineteq;

import com.google.gson.annotations.SerializedName;

/**
 * Response model for /S_ConnectServer endpoint
 * Contains tokenHandle and connection status
 */
public class ConnectServerResponse {
    
    @SerializedName("tokenHandle")
    private int tokenHandle;
    
    @SerializedName("statusCode")
    private int statusCode;
    
    @SerializedName("statusMessage")
    private String statusMessage;
    
    // Constructors
    public ConnectServerResponse() {}
    
    public ConnectServerResponse(int tokenHandle, int statusCode, String statusMessage) {
        this.tokenHandle = tokenHandle;
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
    }
    
    // Getters and Setters
    public int getTokenHandle() { return tokenHandle; }
    public void setTokenHandle(int tokenHandle) { this.tokenHandle = tokenHandle; }
    
    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
    
    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
    
    public boolean isSuccess() {
        return statusCode == 0;
    }
    
    @Override
    public String toString() {
        return "ConnectServerResponse{" +
                "tokenHandle=" + tokenHandle +
                ", statusCode=" + statusCode +
                ", statusMessage='" + statusMessage + '\'' +
                '}';
    }
}
