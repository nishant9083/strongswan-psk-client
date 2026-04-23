package org.strongswan.android.data.models.fineteq;

import com.google.gson.annotations.SerializedName;

/**
 * Response model for /SK_VPN_Setup endpoint
 * Contains VPN policy configuration details
 */
public class VpnSetupResponse {
    
    @SerializedName("vpnPolicyRuleName")
    private String vpnPolicyRuleName;
    
    @SerializedName("algorithms")
    private String algorithms;
    
    @SerializedName("protocol")
    private String protocol;
    
    @SerializedName("statusCode")
    private int statusCode;
    
    @SerializedName("statusMessage")
    private String statusMessage;
    
    // Constructors
    public VpnSetupResponse() {}
    
    public VpnSetupResponse(String vpnPolicyRuleName, String algorithms, String protocol, 
                            int statusCode, String statusMessage) {
        this.vpnPolicyRuleName = vpnPolicyRuleName;
        this.algorithms = algorithms;
        this.protocol = protocol;
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
    }
    
    // Getters and Setters
    public String getVpnPolicyRuleName() { return vpnPolicyRuleName; }
    public void setVpnPolicyRuleName(String vpnPolicyRuleName) { this.vpnPolicyRuleName = vpnPolicyRuleName; }
    
    public String getAlgorithms() { return algorithms; }
    public void setAlgorithms(String algorithms) { this.algorithms = algorithms; }
    
    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
    
    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
    
    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
    
    public boolean isSuccess() {
        return statusCode == 0;
    }
    
    @Override
    public String toString() {
        return "VpnSetupResponse{" +
                "vpnPolicyRuleName='" + vpnPolicyRuleName + '\'' +
                ", algorithms='" + algorithms + '\'' +
                ", protocol='" + protocol + '\'' +
                ", statusCode=" + statusCode +
                ", statusMessage='" + statusMessage + '\'' +
                '}';
    }
}
