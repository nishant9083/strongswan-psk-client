package org.strongswan.android.logic.fineteq.manager;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.os.Build;
import android.util.Log;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

/**
 * DeviceInfoCollector
 * Collects device information required for FinteQ API calls
 * MVP Phase: Basic implementation
 */
public class DeviceInfoCollector {

    private static final String TAG = "DeviceInfoCollector";
    private final Context context;

    public DeviceInfoCollector(Context context) {
        this.context = context;
    }

    /**
     * Get client's internal (local) IP address
     * @return Internal IP address or null if not available
     */
    public String getClientInternalIP() {
		try {
			ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
			Network active = cm.getActiveNetwork();
			if (active != null) {
				LinkProperties lp = cm.getLinkProperties(active);
				if (lp != null) {
					for (LinkAddress la : lp.getLinkAddresses()) {
						InetAddress addr = la.getAddress();
						if (addr instanceof java.net.Inet4Address) {
							return addr.getHostAddress();
						}
					}
				}
			}
		} catch (Exception e) {
            Log.e(TAG, "Error getting internal IP: " + e.getMessage());
        }

        // Fallback to hardcoded value for MVP
        Log.w(TAG, "Could not determine internal IP, using default");
        return "192.168.1.100";
    }

    /**
     * Get client's global (external) IP address
     * MVP: Return placeholder - this should be fetched from server or API
     * @return Global IP address
     */
    public String getClientGlobalIP() {
        // For MVP, this is a placeholder
        // In production, this should be obtained from:
        // 1. Server response in first API call
        // 2. External IP lookup service
        Log.d(TAG, "Using placeholder global IP for MVP");
        return "103.147.138.252";  // This is a documentation IP address
    }

    /**
     * Get client's operating system
     * @return OS name (Android for this app)
     */
    public String getClientOS() {
        return "Android";
    }

    /**
     * Get Android version
     */
    public int getAndroidVersion() {
        return Build.VERSION.SDK_INT;
    }

    /**
     * Get device model
     */
    public String getDeviceModel() {
        return Build.MODEL;
    }

    /**
     * Get device manufacturer
     */
    public String getDeviceManufacturer() {
        return Build.MANUFACTURER;
    }

    /**
     * Check if device has internet connectivity
     */
    public boolean hasInternetConnectivity() {
        try {
            ConnectivityManager connectivityManager =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

            if (connectivityManager != null) {
                Network activeNetwork = connectivityManager.getActiveNetwork();
                if (activeNetwork == null) {
                    return false;
                }
                return true;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking internet connectivity: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get complete device info for logging/debugging
     */
    public String getDeviceInfoSummary() {
        return String.format(
                "Device: %s %s | Android: %d | Internal IP: %s | Global IP: %s",
                getDeviceManufacturer(),
                getDeviceModel(),
                getAndroidVersion(),
                getClientInternalIP(),
                getClientGlobalIP()
        );
    }
}
