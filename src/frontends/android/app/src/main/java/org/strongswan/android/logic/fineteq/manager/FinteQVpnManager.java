package org.strongswan.android.logic.fineteq.manager;

import android.content.Context;
import android.util.Log;
import org.strongswan.android.data.VpnProfile;
import org.strongswan.android.data.VpnType;
import org.strongswan.android.data.models.fineteq.ConnectServerRequest;
import org.strongswan.android.data.models.fineteq.ConnectServerResponse;
import org.strongswan.android.data.models.fineteq.AuthenticationFinishRequest;
import org.strongswan.android.data.models.fineteq.AuthenticationFinishResponse;
import org.strongswan.android.data.models.fineteq.VpnSetupRequest;
import org.strongswan.android.data.models.fineteq.VpnSetupResponse;
import org.strongswan.android.logic.fineteq.FinteQApiConstants;
import org.strongswan.android.logic.fineteq.api.RetrofitClient;
import org.strongswan.android.logic.fineteq.api.FinteQApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * FinteQVpnManager
 * Main orchestrator for VPN setup using FinteQ APIs
 * MVP Phase: Implements 3-step API flow and creates VpnProfile
 *
 * Flow:
 * 1. Call /S_ConnectServer → get tokenHandle
 * 2. Call /SK_authentication_finish → verify authentication
 * 3. Call /SK_VPN_Setup → get VPN policy details
 * 4. Create VpnProfile with the details received
 */
public class FinteQVpnManager {

    private static final String TAG = "FinteQ-VpnManager";
    private Context context;
    private DeviceInfoCollector deviceCollector;
    private FinteQVpnManagerCallback callback;

    // Callback interface for async operations
    public interface FinteQVpnManagerCallback {
        void onVpnProfileCreated(VpnProfile profile);
        void onError(String errorMessage, int errorCode);
    }

    public FinteQVpnManager(Context context) {
        this.context = context;
        this.deviceCollector = new DeviceInfoCollector(context);
    }

    /**
     * Set callback for async operations
     */
    public void setCallback(FinteQVpnManagerCallback callback) {
        this.callback = callback;
    }

    /**
     * Start VPN setup process
     * Executes 3 API calls in sequence to setup VPN
     */
    public void startVpnSetup() {
        Log.d(TAG, "=== VPN Setup Started ===");

        // Get device info
        String internalIP = deviceCollector.getClientInternalIP();
        String globalIP = deviceCollector.getClientGlobalIP();
        String osInfo = deviceCollector.getClientOS();

        Log.d(TAG, "Device Info - Internal IP: " + internalIP + ", Global IP: " + globalIP + ", OS: " + osInfo);

        // Step 1: Call /S_ConnectServer
        step1ConnectServer(internalIP, globalIP, osInfo);
    }

    /**
     * STEP 1: Certificate Validation and Token Generation
     * POST /S_ConnectServer
     */
    private void step1ConnectServer(String internalIP, String globalIP, String osInfo) {
        Log.d(TAG, "STEP 1: Calling /S_ConnectServer");

        // Create request with device info (certs are null/hardcoded for MVP)
        ConnectServerRequest request = new ConnectServerRequest(internalIP, globalIP, osInfo);

        FinteQApiService apiService = RetrofitClient.getApiService();
        Call<ConnectServerResponse> call = apiService.connectServer(request);

        call.enqueue(new Callback<ConnectServerResponse>() {
            @Override
            public void onResponse(Call<ConnectServerResponse> call, Response<ConnectServerResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ConnectServerResponse connectResponse = response.body();
                    Log.d(TAG, "STEP 1 Success: " + connectResponse.toString());

                    int tokenHandle = connectResponse.getTokenHandle();

                    // Proceed to Step 2
                    step2AuthenticationFinish(tokenHandle);
                } else {
                    String error = "STEP 1 Failed: " + response.code() + " " + response.message();
                    Log.e(TAG, error);
                    if (callback != null) {
                        callback.onError(error, response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<ConnectServerResponse> call, Throwable t) {
                String error = "STEP 1 Failed: " + t.getMessage();
                Log.e(TAG, error);
                if (callback != null) {
                    callback.onError(error, -1);
                }
            }
        });
    }

    /**
     * STEP 2: Finish VPN Authentication
     * POST /SK_authentication_finish
     */
    private void step2AuthenticationFinish(int tokenHandle) {
        Log.d(TAG, "STEP 2: Calling /SK_authentication_finish with tokenHandle: " + tokenHandle);

        // For MVP, use hardcoded cClient
        byte[] cClient = new byte[] {0x00}; // Hardcoded placeholder

        AuthenticationFinishRequest request = new AuthenticationFinishRequest(tokenHandle, cClient);

        FinteQApiService apiService = RetrofitClient.getApiService();
        Call<AuthenticationFinishResponse> call = apiService.authenticationFinish(request);

        call.enqueue(new Callback<AuthenticationFinishResponse>() {
            @Override
            public void onResponse(Call<AuthenticationFinishResponse> call, Response<AuthenticationFinishResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthenticationFinishResponse authResponse = response.body();
                    Log.d(TAG, "STEP 2 Success: " + authResponse.toString());

                    // Proceed to Step 3
                    step3VpnSetup(tokenHandle);
                } else {
                    String error = "STEP 2 Failed: " + response.code() + " " + response.message();
                    Log.e(TAG, error);
                    if (callback != null) {
                        callback.onError(error, response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<AuthenticationFinishResponse> call, Throwable t) {
                String error = "STEP 2 Failed: " + t.getMessage();
                Log.e(TAG, error);
                if (callback != null) {
                    callback.onError(error, -1);
                }
            }
        });
    }

    /**
     * STEP 3: VPN Setup - Get VPN Configuration
     * POST /SK_VPN_Setup
     */
    private void step3VpnSetup(int tokenHandle) {
        Log.d(TAG, "STEP 3: Calling /SK_VPN_Setup with tokenHandle: " + tokenHandle);

        VpnSetupRequest request = new VpnSetupRequest(tokenHandle, "Success");

        FinteQApiService apiService = RetrofitClient.getApiService();
        Call<VpnSetupResponse> call = apiService.vpnSetup(request);

        call.enqueue(new Callback<VpnSetupResponse>() {
            @Override
            public void onResponse(Call<VpnSetupResponse> call, Response<VpnSetupResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    VpnSetupResponse vpnResponse = response.body();
                    Log.d(TAG, "STEP 3 Success: " + vpnResponse.toString());

                    // Create VpnProfile from the response
                    VpnProfile profile = createVpnProfile(vpnResponse);

                    if (profile != null) {
                        Log.d(TAG, "=== VPN Profile Created Successfully ===");
                        if (callback != null) {
                            callback.onVpnProfileCreated(profile);
                        }
                    } else {
                        if (callback != null) {
                            callback.onError("Failed to create VPN profile", -1);
                        }
                    }
                } else {
                    String error = "STEP 3 Failed: " + response.code() + " " + response.message();
                    Log.e(TAG, error);
                    if (callback != null) {
                        callback.onError(error, response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<VpnSetupResponse> call, Throwable t) {
                String error = "STEP 3 Failed: " + t.getMessage();
                Log.e(TAG, error);
                if (callback != null) {
                    callback.onError(error, -1);
                }
            }
        });
    }

    /**
     * Create VpnProfile from API response
     * Maps API response fields to VpnProfile using existing StrongSwan model
     */
    private VpnProfile createVpnProfile(VpnSetupResponse vpnResponse) {
        try {
            VpnProfile profile = new VpnProfile();

            // Set name from VPN policy rule name
            String profileName = vpnResponse.getVpnPolicyRuleName();
            if (profileName != null && !profileName.isEmpty()) {
                profile.setName(profileName);
            } else {
                profile.setName("FinteQ-VPN-Profile");
            }

            // Set gateway (server address)
            profile.setGateway(FinteQApiConstants.SERVER_GLOBAL_IP);
			profile.setRemoteId(FinteQApiConstants.SERVER_REMOTE_IP);
			profile.setLocalId(deviceCollector.getClientInternalIP());


            // Parse algorithms to extract IKE and ESP proposals
            String algorithms = vpnResponse.getAlgorithms();
            if (algorithms != null && !algorithms.isEmpty()) {
                // Example: "esp:sha256-aes128" -> parse to IKE and ESP
                // For MVP, set both to the same value
                profile.setEspProposal(algorithms.substring(4));
                profile.setIkeProposal("aes128-sha256-modp2048"); // Default IKE proposal
            }

            // Set PSK (hardcoded for MVP)
            profile.setPresharedKey(FinteQApiConstants.HARDCODED_ENCRYPTION_KEY);

            // Set protocol
            String protocol = vpnResponse.getProtocol();
            if (protocol != null && !protocol.isEmpty()) {
                Log.d(TAG, "Protocol from API: " + protocol);
            }

            // Set VPN type (IKEv1 is assumed from architecture)
            profile.setVpnType(VpnType.IPSEC_PSK);

            // Optional: Set other defaults
            profile.setPort(500); // Default IKE port
            profile.setMTU(1500);
            profile.setNATKeepAlive(20);

			Log.d(TAG, "VpnProfile created: Name=" + profile.getName()
				+ ", Gateway=" + profile.getGateway()
				+ ", ESP=" + profile.getEspProposal()
				+ ", IKE=" + profile.getIkeProposal()
				+ ", VpnType=" + profile.getVpnType());

            return profile;
        } catch (Exception e) {
            Log.e(TAG, "Error creating VPN profile: " + e.getMessage());
            return null;
        }
    }
}
