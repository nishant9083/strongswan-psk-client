package org.strongswan.android.data.models.fineteq;

import com.google.gson.annotations.SerializedName;

/**
 * Request model for /S_ConnectServer endpoint
 * Step 1: Certificate Validation and Token Generation
 */
public class ConnectServerRequest {

    @SerializedName("certDongleEnc")
    private byte[] certDongleEnc;

    @SerializedName("certDongleSign")
    private byte[] certDongleSign;

    @SerializedName("eccCertDongleSign")
    private byte[] eccCertDongleSign;

    @SerializedName("clientInternalIP")
    private String clientInternalIP;

    @SerializedName("clientGlobalIP")
    private String clientGlobalIP;

    @SerializedName("clientOS")
    private String clientOS;

    @SerializedName("certUser")
    private byte[] certUser;

    // Constructors
    public ConnectServerRequest() {}

    public ConnectServerRequest(String clientInternalIP, String clientGlobalIP, String clientOS) {
        this.clientInternalIP = clientInternalIP;
        this.clientGlobalIP = clientGlobalIP;
        this.clientOS = "Linux";
        this.certDongleEnc = null;  // Hardcoded for MVP
        this.certDongleSign = null;
        this.eccCertDongleSign = null;
        this.certUser = null;
    }

    // Getters and Setters
    public byte[] getCertDongleEnc() { return certDongleEnc; }
    public void setCertDongleEnc(byte[] certDongleEnc) { this.certDongleEnc = certDongleEnc; }

    public byte[] getCertDongleSign() { return certDongleSign; }
    public void setCertDongleSign(byte[] certDongleSign) { this.certDongleSign = certDongleSign; }

    public byte[] getEccCertDongleSign() { return eccCertDongleSign; }
    public void setEccCertDongleSign(byte[] eccCertDongleSign) { this.eccCertDongleSign = eccCertDongleSign; }

    public String getClientInternalIP() { return clientInternalIP; }
    public void setClientInternalIP(String clientInternalIP) { this.clientInternalIP = clientInternalIP; }

    public String getClientGlobalIP() { return clientGlobalIP; }
    public void setClientGlobalIP(String clientGlobalIP) { this.clientGlobalIP = clientGlobalIP; }

    public String getClientOS() { return clientOS; }
    public void setClientOS(String clientOS) { this.clientOS = clientOS; }

    public byte[] getCertUser() { return certUser; }
    public void setCertUser(byte[] certUser) { this.certUser = certUser; }
}
