package com.example.appmusic;

import java.io.Serializable;

/**
 * Model class to represent a song (local or from API)
 */
public class Song implements Serializable {
    private String id;
    private String title;
    private String artist;
    private String filePath;  // For local files or streaming URL
    private String artworkUrl;
    private long duration;
    private boolean isOnline;

    // Constructor for local files
    public Song(String title, String filePath) {
        this.id = String.valueOf(filePath.hashCode());
        this.title = title;
        this.artist = "Local";
        this.filePath = filePath;
        this.artworkUrl = null;
        this.duration = 0;
        this.isOnline = false;
    }
    
    // Constructor for online tracks (iTunes API)
    public Song(String id, String title, String artist, String streamUrl, String artworkUrl, long duration) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.filePath = streamUrl;
        this.artworkUrl = artworkUrl;
        this.duration = duration;
        this.isOnline = true;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public String getArtworkUrl() {
        return artworkUrl;
    }
    
    public void setArtworkUrl(String artworkUrl) {
        this.artworkUrl = artworkUrl;
    }
    
    public long getDuration() {
        return duration;
    }
    
    public void setDuration(long duration) {
        this.duration = duration;
    }
    
    public boolean isOnline() {
        return isOnline;
    }
    
    public String getDisplayDuration() {
        if (duration <= 0) return "";
        int seconds = (int) (duration / 1000);
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
