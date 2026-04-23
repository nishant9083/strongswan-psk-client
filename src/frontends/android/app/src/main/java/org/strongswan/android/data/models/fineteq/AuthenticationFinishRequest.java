package org.strongswan.android.data.models.fineteq;

import com.google.gson.annotations.SerializedName;

/**
 * Request model for /SK_authentication_finish endpoint
 * Step 2: Complete VPN authentication with encrypted client data
 */
public class AuthenticationFinishRequest {
    
    @SerializedName("tokenHandle")
    private int tokenHandle;
    
    @SerializedName("cClient")
    private byte[] cClient;
    
    // Constructors
    public AuthenticationFinishRequest() {}
    
    public AuthenticationFinishRequest(int tokenHandle, byte[] cClient) {
        this.tokenHandle = tokenHandle;
        this.cClient = cClient;
    }
    
    // Getters and Setters
    public int getTokenHandle() { return tokenHandle; }
    public void setTokenHandle(int tokenHandle) { this.tokenHandle = tokenHandle; }
    
    public byte[] getCClient() { return cClient; }
    public void setCClient(byte[] cClient) { this.cClient = cClient; }
}
