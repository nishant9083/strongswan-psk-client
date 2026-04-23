package org.strongswan.android.logic.fineteq;

import android.content.Context;
import android.util.Log;
import org.strongswan.android.data.VpnProfile;
import org.strongswan.android.logic.fineteq.manager.FinteQVpnManager;

/**
 * FinteQInitializer
 * Helper class to initialize FinteQ VPN setup on app startup
 * MVP Phase: Executes 3-step API flow to get VPN details and creates VpnProfile
 */
public class FinteQInitializer {
    
    private static final String TAG = "FinteQ-Initializer";
    private static FinteQVpnManager vpnManager;
    private static boolean initialized = false;
    
    /**
     * Initialize FinteQ VPN on app startup (asynchronous)
     * @param context Application context
     * @param callback Callback for VPN profile creation or error
     */
    public static synchronized void initializeVpnSetup(Context context, 
                                                       FinteQVpnManager.FinteQVpnManagerCallback callback) {
        if (initialized) {
            Log.d(TAG, "FinteQ already initialized");
            return;
        }
        
        try {
            Log.d(TAG, "=== Initializing FinteQ VPN Setup ===");
            
            // Create VPN manager
            vpnManager = new FinteQVpnManager(context);
            vpnManager.setCallback(callback);
            
            // Start the 3-step VPN setup process
            vpnManager.startVpnSetup();
            
            initialized = true;
            Log.d(TAG, "VPN Setup process initiated");
            
        } catch (Exception e) {
            Log.e(TAG, "Error initializing VPN setup: " + e.getMessage());
            initialized = false;
            if (callback != null) {
                callback.onError("Initialization failed: " + e.getMessage(), -1);
            }
        }
    }
    
    /**
     * Get VPN manager (after initialization)
     */
    public static FinteQVpnManager getVpnManager() {
        if (vpnManager == null) {
            Log.w(TAG, "VPN Manager not initialized");
        }
        return vpnManager;
    }
    
    /**
     * Check if initialized
     */
    public static boolean isInitialized() {
        return initialized && vpnManager != null;
    }
    
    /**
     * Shutdown and cleanup (on app exit)
     */
    public static synchronized void shutdown() {
        if (vpnManager != null) {
            vpnManager = null;
        }
        initialized = false;
        Log.d(TAG, "FinteQ VPN Manager shutdown");
    }
    
    /**
     * Reset initialization (for testing)
     */
    public static synchronized void reset() {
        shutdown();
    }
}
