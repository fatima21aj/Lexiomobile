package com.app.lexio.network;

import android.content.Context;
import android.content.SharedPreferences;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;

public class ApiClient {
    private static final String BASE_URL = "http://192.168.1.13/fypp/api/";
    private static Retrofit retrofit = null;
    private static Context appContext;

    // Initialize with application context - MUST BE CALLED FIRST
    public static void init(Context context) {
        appContext = context.getApplicationContext();
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient.Builder httpClient = new OkHttpClient.Builder();

            // Add authentication interceptor
            httpClient.addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request original = chain.request();

                    // Get auth token from SharedPreferences
                    String token = null;
                    if (appContext != null) {
                        SharedPreferences prefs = appContext.getSharedPreferences("LexioPrefs", Context.MODE_PRIVATE);
                        token = prefs.getString("auth_token", null);
                    }

                    // Add authorization header if token exists
                    Request.Builder requestBuilder = original.newBuilder();
                    if (token != null && !token.isEmpty()) {
                        requestBuilder.addHeader("Authorization", "Bearer " + token);
                    }

                    Request request = requestBuilder.build();
                    return chain.proceed(request);
                }
            });

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    // Reset client (useful after logout)
    public static void resetClient() {
        retrofit = null;
    }
}