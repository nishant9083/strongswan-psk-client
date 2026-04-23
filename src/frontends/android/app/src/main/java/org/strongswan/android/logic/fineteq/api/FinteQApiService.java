package org.strongswan.android.logic.fineteq.api;

import org.strongswan.android.data.models.fineteq.ConnectServerRequest;
import org.strongswan.android.data.models.fineteq.ConnectServerResponse;
import org.strongswan.android.data.models.fineteq.AuthenticationFinishRequest;
import org.strongswan.android.data.models.fineteq.AuthenticationFinishResponse;
import org.strongswan.android.data.models.fineteq.VpnSetupRequest;
import org.strongswan.android.data.models.fineteq.VpnSetupResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * Retrofit service interface for FinteQ API endpoints
 */
public interface FinteQApiService {
    
    /**
     * Step 1: Certificate Validation and Token Generation
     */
    @POST("S_ConnectServer")
    Call<ConnectServerResponse> connectServer(@Body ConnectServerRequest request);
    
    /**
     * Step 2: Complete VPN Authentication
     */
    @POST("SK_authentication_finish")
    Call<AuthenticationFinishResponse> authenticationFinish(@Body AuthenticationFinishRequest request);
    
    /**
     * Step 3: VPN Setup - Get VPN Policy Configuration
     */
    @POST("SK_VPN_Setup")
    Call<VpnSetupResponse> vpnSetup(@Body VpnSetupRequest request);
    
    /**
     * Step 4: VPN Cleanup - Delete VPN Entry (called on disconnect)
     * For MVP, not used yet
     */
    // @POST("SK_VPN_SetupEnd")
    // Call<VpnSetupEndResponse> vpnSetupEnd(@Body VpnSetupEndRequest request);
}
