package com.example.appmusic.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * iTunes API response models
 */
public class ITunesResponse {
    @SerializedName("resultCount")
    private int resultCount;
    
    @SerializedName("results")
    private List<ITunesTrack> results;
    
    public int getResultCount() {
        return resultCount;
    }
    
    public List<ITunesTrack> getResults() {
        return results;
    }
    
    public static class ITunesTrack {
        @SerializedName("trackId")
        private long trackId;
        
        @SerializedName("trackName")
        private String trackName;
        
        @SerializedName("artistName")
        private String artistName;
        
        @SerializedName("previewUrl")
        private String previewUrl;
        
        @SerializedName("artworkUrl100")
        private String artworkUrl100;
        
        @SerializedName("trackTimeMillis")
        private long trackTimeMillis;
        
        public long getTrackId() {
            return trackId;
        }
        
        public String getTrackName() {
            return trackName != null ? trackName : "Unknown Track";
        }
        
        public String getArtistName() {
            return artistName != null ? artistName : "Unknown Artist";
        }
        
        public String getPreviewUrl() {
            return previewUrl;
        }
        
        public String getArtworkUrl100() {
            return artworkUrl100;
        }
        
        public long getTrackTimeMillis() {
            return trackTimeMillis;
        }
    }
}
