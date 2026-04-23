package org.strongswan.android.logic.fineteq.api;

import android.util.Log;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import org.strongswan.android.logic.fineteq.FinteQApiConstants;
import java.util.concurrent.TimeUnit;

/**
 * Retrofit HTTP Client for FinteQ API communication
 */
public class RetrofitClient {
    
    private static final String TAG = "FinteQ-RetrofitClient";
    private static Retrofit retrofit = null;
    private static FinteQApiService apiService = null;
    
    /**
     * Get or create Retrofit instance
     */
    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(FinteQApiConstants.BASE_URL)
                    .client(getOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
    
    /**
     * Get FinteQ API Service interface
     */
    public static FinteQApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofitInstance().create(FinteQApiService.class);
        }
        return apiService;
    }
    
    /**
     * Configure OkHttp client with logging and timeouts
     */
    private static OkHttpClient getOkHttpClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor(message -> 
            Log.d(TAG, "OkHttp: " + message)
        );
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        return new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(FinteQApiConstants.CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(FinteQApiConstants.READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(FinteQApiConstants.WRITE_TIMEOUT, TimeUnit.SECONDS)
                .build();
    }
    
    /**
     * Reset client (for testing or re-initialization)
     */
    public static void reset() {
        retrofit = null;
        apiService = null;
    }
}
