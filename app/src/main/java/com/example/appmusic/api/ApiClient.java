package com.example.appmusic.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit client for iTunes API
 */
public class ApiClient {
    private static final String BASE_URL = "https://itunes.apple.com/";
    private static Retrofit retrofit = null;
    
    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
    
    public static MusicApi getMusicApi() {
        return getClient().create(MusicApi.class);
    }
}
