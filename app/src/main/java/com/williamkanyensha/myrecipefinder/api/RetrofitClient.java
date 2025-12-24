package com.williamkanyensha.myrecipefinder.api;

import okhttp3.Dns;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    private static final String BASE_URL = "https://api.spoonacular.com/";
    private static Retrofit retrofit = null;
    
    public static Retrofit getClient() {
        if (retrofit == null) {
            // Create logging interceptor
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            // Custom DNS resolver to use Google's DNS servers
            Dns dns = new Dns() {
                @Override
                public List<InetAddress> lookup(String hostname) throws UnknownHostException {
                    // If default DNS fails, try using Google's public DNS
                    try {
                        return Dns.SYSTEM.lookup(hostname);
                    } catch (UnknownHostException e) {
                        // Fallback: Try using alternative approach
                        List<InetAddress> result = new ArrayList<>();
                        try {
                            // Google's DNS
                            result.add(InetAddress.getByName("8.8.8.8"));
                            result.add(InetAddress.getByName("8.8.4.4"));
                        } catch (UnknownHostException ignored) {
                        }
                        if (result.isEmpty()) {
                            throw e;
                        }
                        return result;
                    }
                }
            };
            
            // Create OkHttp client with enhanced network configuration
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .dns(dns)
                    .addInterceptor(loggingInterceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)  // Enable automatic retry on connection failures
                    .build();
            
            // Create Retrofit instance
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
    
    public static SpoonacularApiService getApiService() {
        return getClient().create(SpoonacularApiService.class);
    }
}
