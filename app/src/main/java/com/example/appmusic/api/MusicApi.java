package com.example.appmusic.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * iTunes Search API interface
 * https://itunes.apple.com/search
 */
public interface MusicApi {
    
    /**
     * Search for music tracks
     * @param term Search term (artist, song, album)
     * @param media Media type (default: music)
     * @param limit Number of results (default: 50)
     * @return iTunes API response with track list
     */
    @GET("search")
    Call<ITunesResponse> searchMusic(
            @Query("term") String term,
            @Query("media") String media,
            @Query("limit") int limit
    );
}
