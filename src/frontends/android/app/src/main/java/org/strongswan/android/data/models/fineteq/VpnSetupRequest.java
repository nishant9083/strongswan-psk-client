package org.strongswan.android.data.models.fineteq;

import com.google.gson.annotations.SerializedName;

/**
 * Request model for /SK_VPN_Setup endpoint
 * Step 3: Request VPN configuration setup
 */
public class VpnSetupRequest {
    
    @SerializedName("tokenHandle")
    private int tokenHandle;
    
    @SerializedName("message")
    private String message;
    
    // Constructors
    public VpnSetupRequest() {}
    
    public VpnSetupRequest(int tokenHandle, String message) {
        this.tokenHandle = tokenHandle;
        this.message = message;
    }
    
    // Getters and Setters
    public int getTokenHandle() { return tokenHandle; }
    public void setTokenHandle(int tokenHandle) { this.tokenHandle = tokenHandle; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
