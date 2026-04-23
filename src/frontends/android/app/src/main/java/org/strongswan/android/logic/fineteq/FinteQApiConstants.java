package org.strongswan.android.logic.fineteq;

/**
 * FinteQ API Constants
 * Contains all API endpoints, base URLs, and timeout configurations
 */
public class FinteQApiConstants {

    // Base URL for FinteQ server
    public static final String BASE_URL = "https://framework.uat.dcservices.in/";

    // API Endpoints
    public static final String ENDPOINT_CONNECT_SERVER = "S_ConnectServer";
    public static final String ENDPOINT_AUTH_FINISH = "SK_authentication_finish";
    public static final String ENDPOINT_VPN_SETUP = "SK_VPN_Setup";
    public static final String ENDPOINT_VPN_SETUP_END = "SK_VPN_SetupEnd";

    // Server IP Addresses
    public static final String SERVER_GLOBAL_IP = "220.156.188.47";
    public static final String SERVER_REMOTE_IP = "10.10.10.232";
    public static final String REMOTE_SUBNET = "10.0.0.0/8";

    // Encryption Keys (HARDCODED for MVP - to be replaced)
    public static final String HARDCODED_ENCRYPTION_KEY = "4469676974616c46696e5465515365637265744b657956504e54657374696e67";

    // Timeouts (in seconds)
    public static final long CONNECT_TIMEOUT = 30;
    public static final long READ_TIMEOUT = 30;
    public static final long WRITE_TIMEOUT = 30;

    // Error Codes
    public static final int ERROR_CODE_SUCCESS = 0;
    public static final int ERROR_CODE_API_FAILED = -1000;
    public static final int ERROR_CODE_SERVER_CERT_MISMATCH = -1003;
    public static final int ERROR_CODE_DATA_MISMATCH = -1006;
    public static final int ERROR_CODE_CLIENT_PUBLIC_KEY_MISSING = -1007;
    public static final int ERROR_CODE_CLIENT_DATA_NULL = -1009;
    public static final int ERROR_CODE_TOKEN_HANDLE_NOT_MATCHED = -1011;
    public static final int ERROR_CODE_INTERNAL_SERVER_ERROR = 500;
}
