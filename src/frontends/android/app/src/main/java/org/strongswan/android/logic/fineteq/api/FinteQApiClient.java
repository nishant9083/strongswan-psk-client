package org.strongswan.android.logic.fineteq.api;

import android.content.Context;
import org.strongswan.android.data.models.fineteq.*;
import org.strongswan.android.logic.fineteq.FinteQApiConstants;
import android.util.Log;
import java.io.IOException;
import retrofit2.Call;
import retrofit2.Response;

/**
 * FinteQ API Client
 * Orchestrates all API calls to establish VPN connection
 * MVP Phase: Implements 3 main API calls with hardcoded values
 */
public class FinteQApiClient {
    
    private static final String TAG = "FinteQApiClient";
    private final FinteQApiService apiService;
    private final Context context;
    private int currentTokenHandle = 0;
    
    // MVP: Hardcoded values
    private static final String HARDCODED_CCLIENT = "hardcoded_cclient_data";
    private static final String CLIENT_OS = "Android";
    
    public FinteQApiClient(Context context) {
        this.context = context;
        this.apiService = RetrofitClient.getApiService();
    }
    
    /**
     * STEP 1: Call S_ConnectServer to get tokenHandle
     * Sends device info and certificates to server
     * @param clientInternalIP Internal IP of client
     * @param clientGlobalIP Global IP of client
     * @return ConnectServerResponse with tokenHandle
     */
    public ConnectServerResponse callConnectServer(String clientInternalIP, String clientGlobalIP) 
            throws IOException {
        try {
            Log.d(TAG, "Step 1: Calling S_ConnectServer...");
            Log.d(TAG, "  Internal IP: " + clientInternalIP + ", Global IP: " + clientGlobalIP);
            
            // Create request with hardcoded certificates (null for MVP)
            ConnectServerRequest request = new ConnectServerRequest(
                    clientInternalIP,
                    clientGlobalIP,
                    CLIENT_OS
            );
            
            // Make synchronous API call
            Call<ConnectServerResponse> call = apiService.connectServer(request);
            Response<ConnectServerResponse> response = call.execute();
            
            if (!response.isSuccessful()) {
                String errorMsg = "HTTP Error: " + response.code() + " " + response.message();
                Log.e(TAG, errorMsg);
                throw new IOException(errorMsg);
            }
            
            ConnectServerResponse result = response.body();
            if (result == null) {
                throw new IOException("Empty response from connectServer");
            }
            
            if (result.isSuccess()) {
                this.currentTokenHandle = result.getTokenHandle();
                Log.d(TAG, "Step 1 SUCCESS: Got tokenHandle = " + this.currentTokenHandle);
            } else {
                Log.e(TAG, "Step 1 FAILED: Status Code = " + result.getStatusCode() + ", Message = " + result.getStatusMessage());
            }
            
            return result;
            
        } catch (Exception e) {
            Log.e(TAG, "Error in callConnectServer");
            throw new IOException("callConnectServer failed", e);
        }
    }
    
    /**
     * STEP 2: Call SK_authentication_finish with hardcoded cClient
     * Sends encrypted client data and tokenHandle to server
     * @return AuthenticationFinishResponse with server's response
     */
    public AuthenticationFinishResponse callAuthenticationFinish() 
            throws IOException {
        try {
            Log.d(TAG, "Step 2: Calling SK_authentication_finish...");
            Log.d(TAG, "  TokenHandle: " + this.currentTokenHandle);
            
            if (this.currentTokenHandle == 0) {
                throw new IOException("Invalid tokenHandle. Call connectServer first.");
            }
            
            // Create request with hardcoded cClient (MVP)
            AuthenticationFinishRequest request = new AuthenticationFinishRequest(
                    this.currentTokenHandle,
                    HARDCODED_CCLIENT.getBytes()
            );
            
            // Make synchronous API call
            Call<AuthenticationFinishResponse> call = apiService.authenticationFinish(request);
            Response<AuthenticationFinishResponse> response = call.execute();
            
            if (!response.isSuccessful()) {
                String errorMsg = "HTTP Error: " + response.code() + " " + response.message();
                Log.e(TAG, errorMsg);
                throw new IOException(errorMsg);
            }
            
            AuthenticationFinishResponse result = response.body();
            if (result == null) {
                throw new IOException("Empty response from authenticationFinish");
            }
            
            if (result.isSuccess()) {
                Log.d(TAG, "Step 2 SUCCESS");
            } else {
                Log.e(TAG, "Step 2 FAILED: Status Code = " + result.getStatusCode() + ", Message = " + result.getStatusMessage());
            }
            
            return result;
            
        } catch (Exception e) {
            Log.e(TAG, "Error in callAuthenticationFinish");
            throw new IOException("callAuthenticationFinish failed", e);
        }
    }
    
    /**
     * STEP 3: Call SK_VPN_Setup to get VPN configuration
     * Sends tokenHandle and success message to get VPN policy
     * @return VpnSetupResponse with VPN policy configuration
     */
    public VpnSetupResponse callVpnSetup() 
            throws IOException {
        try {
            Log.d(TAG, "Step 3: Calling SK_VPN_Setup...");
            Log.d(TAG, "  TokenHandle: " + this.currentTokenHandle);
            
            if (this.currentTokenHandle == 0) {
                throw new IOException("Invalid tokenHandle. Call connectServer first.");
            }
            
            // Create request with success message
            VpnSetupRequest request = new VpnSetupRequest(
                    this.currentTokenHandle,
                    "Success"
            );
            
            // Make synchronous API call
            Call<VpnSetupResponse> call = apiService.vpnSetup(request);
            Response<VpnSetupResponse> response = call.execute();
            
            if (!response.isSuccessful()) {
                String errorMsg = "HTTP Error: " + response.code() + " " + response.message();
                Log.e(TAG, errorMsg);
                throw new IOException(errorMsg);
            }
            
            VpnSetupResponse result = response.body();
            if (result == null) {
                throw new IOException("Empty response from vpnSetup");
            }
            
            if (result.isSuccess()) {
                Log.d(TAG, "Step 3 SUCCESS");
                Log.d(TAG, "  VPN Rule: " + result.getVpnPolicyRuleName());
                Log.d(TAG, "  Algorithms: " + result.getAlgorithms());
                Log.d(TAG, "  Protocol: " + result.getProtocol());
            } else {
                Log.e(TAG, "Step 3 FAILED: Status Code = " + result.getStatusCode() + ", Message = " + result.getStatusMessage());
            }
            
            return result;
            
        } catch (Exception e) {
            Log.e(TAG, "Error in callVpnSetup");
            throw new IOException("callVpnSetup failed", e);
        }
    }
    
    /**
     * Execute full VPN setup flow (all 3 API calls)
     * @param clientInternalIP Internal IP of client
     * @param clientGlobalIP Global IP of client
     * @return VpnSetupResponse if all steps successful, null otherwise
     */
    public VpnSetupResponse executeFullVpnSetup(String clientInternalIP, String clientGlobalIP) {
        try {
            Log.d(TAG, "=== Starting Full VPN Setup Flow ===");
            
            // Step 1: Connect Server
            ConnectServerResponse connectResp = callConnectServer(clientInternalIP, clientGlobalIP);
            if (!connectResp.isSuccess()) {
                Log.e(TAG, "VPN Setup failed at Step 1");
                return null;
            }
            
            // Step 2: Authentication Finish
            AuthenticationFinishResponse authResp = callAuthenticationFinish();
            if (!authResp.isSuccess()) {
                Log.e(TAG, "VPN Setup failed at Step 2");
                return null;
            }
            
            // Step 3: VPN Setup
            VpnSetupResponse vpnResp = callVpnSetup();
            if (!vpnResp.isSuccess()) {
                Log.e(TAG, "VPN Setup failed at Step 3");
                return null;
            }
            
            Log.d(TAG, "=== VPN Setup Flow COMPLETED Successfully ===");
            return vpnResp;
            
        } catch (Exception e) {
            Log.e(TAG, "VPN Setup Flow encountered exception");
            return null;
        }
    }
    
    /**
     * Get current token handle (for testing/debugging)
     */
    public int getCurrentTokenHandle() {
        return this.currentTokenHandle;
    }
    
    /**
     * Reset state (between sessions)
     */
    public void reset() {
        this.currentTokenHandle = 0;
        Log.d(TAG, "FinteQApiClient reset");
    }
}
