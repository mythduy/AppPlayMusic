package com.example.appmusic;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import coil.Coil;
import coil.request.ImageRequest;

import com.example.appmusic.api.ApiClient;
import com.example.appmusic.api.ITunesResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Main Activity - Spotify-style UI with online music from iTunes API
 */
public class MainActivity extends AppCompatActivity implements SongAdapter.OnSongClickListener {

    private static final String TAG = "MainActivity";
    private static final int PERMISSION_REQUEST_CODE = 100;
    
    // UI Components
    private RecyclerView recyclerView;
    private View emptyView;
    private TextView songCountTextView;
    private SongAdapter songAdapter;
    
    // Mini Player
    private LinearLayout miniPlayer;
    private ImageView miniPlayerArtwork;
    private TextView miniPlayerTitle, miniPlayerArtist;
    private ImageButton miniPlayerPlayPause, miniPlayerPrevious, miniPlayerNext, miniPlayerClose;
    
    // Music folder path
    private File musicFolder;
    private List<Song> currentPlaylist = new ArrayList<>();
    private Song currentSong;
    private int currentSongIndex = -1;
    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        loadOnlineMusic();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);
        songCountTextView = findViewById(R.id.songCountTextView);
        
        // Mini Player
        miniPlayer = findViewById(R.id.miniPlayer);
        miniPlayerArtwork = findViewById(R.id.miniPlayerArtwork);
        miniPlayerTitle = findViewById(R.id.miniPlayerTitle);
        miniPlayerArtist = findViewById(R.id.miniPlayerArtist);
        miniPlayerPlayPause = findViewById(R.id.miniPlayerPlayPause);
        miniPlayerPrevious = findViewById(R.id.miniPlayerPrevious);
        miniPlayerNext = findViewById(R.id.miniPlayerNext);
        miniPlayerClose = findViewById(R.id.miniPlayerClose);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        songAdapter = new SongAdapter(this);
        recyclerView.setAdapter(songAdapter);
        
        musicFolder = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_MUSIC), "PlayMusic");
        
        setupMiniPlayer();
    }
    
    private void setupMiniPlayer() {
        // Click mini player to open full player
        miniPlayer.setOnClickListener(v -> {
            if (currentSong != null) {
                Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
                intent.putExtra(PlayerActivity.EXTRA_SONG, currentSong);
                startActivity(intent);
            }
        });
        
        // Play/Pause button
        miniPlayerPlayPause.setOnClickListener(v -> {
            Log.d(TAG, "Mini player play/pause clicked, current isPlaying=" + isPlaying);
            if (isPlaying) {
                pauseMusic();
            } else {
                resumeMusic();
            }
        });
        
        // Previous button
        miniPlayerPrevious.setOnClickListener(v -> {
            Log.d(TAG, "Mini player previous clicked");
            playPrevious();
        });
        
        // Next button
        miniPlayerNext.setOnClickListener(v -> {
            Log.d(TAG, "Mini player next clicked");
            playNext();
        });
        
        // Close button
        miniPlayerClose.setOnClickListener(v -> {
            Log.d(TAG, "Mini player close clicked");
            stopMusic();
            miniPlayer.setVisibility(View.GONE);
        });
    }

    /**
     * Load popular music from iTunes API
     */
    private void loadOnlineMusic() {
        songCountTextView.setText("Loading...");
        
        // Search for popular tracks (you can change the search term)
        ApiClient.getMusicApi().searchMusic("top hits 2024", "music", 50)
                .enqueue(new Callback<ITunesResponse>() {
                    @Override
                    public void onResponse(Call<ITunesResponse> call, Response<ITunesResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<ITunesResponse.ITunesTrack> tracks = response.body().getResults();
                            List<Song> songs = new ArrayList<>();
                            
                            for (ITunesResponse.ITunesTrack track : tracks) {
                                if (track.getPreviewUrl() != null) {
                                    Song song = new Song(
                                            String.valueOf(track.getTrackId()),
                                            track.getTrackName(),
                                            track.getArtistName(),
                                            track.getPreviewUrl(),
                                            track.getArtworkUrl100(),
                                            track.getTrackTimeMillis()
                                    );
                                    songs.add(song);
                                }
                            }
                            
                            currentPlaylist = songs;
                            updateUI(songs);
                        } else {
                            Log.e(TAG, "Failed to load music from API");
                            loadLocalMusic();
                        }
                    }

                    @Override
                    public void onFailure(Call<ITunesResponse> call, Throwable t) {
                        Log.e(TAG, "API Error: " + t.getMessage());
                        loadLocalMusic();
                    }
                });
    }

    /**
     * Fallback: Load local MP3 files
     */
    private void loadLocalMusic() {
        List<Song> songs = new ArrayList<>();
        
        if (musicFolder.exists() && musicFolder.isDirectory()) {
            File[] files = musicFolder.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.getName().toLowerCase().endsWith(".mp3")) {
                        String fileName = file.getName();
                        String title = fileName.substring(0, fileName.lastIndexOf('.'));
                        songs.add(new Song(title, file.getAbsolutePath()));
                    }
                }
            }
        }
        
        currentPlaylist = songs;
        updateUI(songs);
    }

    private void updateUI(List<Song> songs) {
        runOnUiThread(() -> {
            songAdapter.setSongList(songs);
            songCountTextView.setText(songs.size() + (songs.size() == 1 ? " song" : " songs"));
            
            if (songs.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onSongClick(Song song, int position) {
        currentSong = song;
        currentSongIndex = position;
        isPlaying = true;
        
        // Show mini player
        miniPlayer.setVisibility(View.VISIBLE);
        updateMiniPlayer();
        
        // Start music service
        playSong(song);
    }
    
    private void playSong(Song song) {
        Intent intent = new Intent(this, MusicService.class);
        intent.setAction(MusicService.ACTION_PLAY);
        intent.putExtra(MusicService.EXTRA_FILE_PATH, song.getFilePath());
        intent.putExtra(MusicService.EXTRA_SONG_TITLE, song.getTitle());
        intent.putExtra(MusicService.EXTRA_ARTIST, song.getArtist());
        intent.putExtra(MusicService.EXTRA_ARTWORK_URL, song.getArtworkUrl());
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }
    
    public void playNext() {
        if (currentPlaylist.isEmpty()) return;
        
        currentSongIndex = (currentSongIndex + 1) % currentPlaylist.size();
        currentSong = currentPlaylist.get(currentSongIndex);
        isPlaying = true;
        
        updateMiniPlayer();
        playSong(currentSong);
    }
    
    public void playPrevious() {
        if (currentPlaylist.isEmpty()) return;
        
        currentSongIndex--;
        if (currentSongIndex < 0) {
            currentSongIndex = currentPlaylist.size() - 1;
        }
        
        currentSong = currentPlaylist.get(currentSongIndex);
        isPlaying = true;
        
        updateMiniPlayer();
        playSong(currentSong);
    }
    
    public Song getCurrentSong() {
        return currentSong;
    }
    
    public boolean isPlaying() {
        return isPlaying;
    }
    
    public void setPlaying(boolean playing) {
        isPlaying = playing;
        updatePlayPauseButton();
    }
    
    private void updateMiniPlayer() {
        if (currentSong == null) return;
        
        miniPlayerTitle.setText(currentSong.getTitle());
        miniPlayerArtist.setText(currentSong.getArtist());
        updatePlayPauseButton();
        
        // Load artwork
        if (currentSong.getArtworkUrl() != null && !currentSong.getArtworkUrl().isEmpty()) {
            ImageRequest request = new ImageRequest.Builder(this)
                    .data(currentSong.getArtworkUrl())
                    .target(miniPlayerArtwork)
                    .build();
            Coil.imageLoader(this).enqueue(request);
        }
    }
    
    private void updatePlayPauseButton() {
        if (isPlaying) {
            miniPlayerPlayPause.setImageResource(android.R.drawable.ic_media_pause);
        } else {
            miniPlayerPlayPause.setImageResource(android.R.drawable.ic_media_play);
        }
    }
    
    private void pauseMusic() {
        Log.d(TAG, "MainActivity: Pausing music");
        Intent intent = new Intent(this, MusicService.class);
        intent.setAction(MusicService.ACTION_PAUSE);
        startService(intent);
        isPlaying = false;
        updatePlayPauseButton();
    }
    
    private void resumeMusic() {
        Log.d(TAG, "MainActivity: Resuming music");
        Intent intent = new Intent(this, MusicService.class);
        intent.setAction(MusicService.ACTION_RESUME);
        startService(intent);
        isPlaying = true;
        updatePlayPauseButton();
    }
    
    private void stopMusic() {
        Intent intent = new Intent(this, MusicService.class);
        intent.setAction(MusicService.ACTION_STOP);
        startService(intent);
        isPlaying = false;
        currentSong = null;
    }
    
    private BroadcastReceiver playbackReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.d(TAG, "MainActivity received broadcast: " + action);
            if (MusicService.ACTION_PLAYBACK_STATE_CHANGED.equals(action)) {
                isPlaying = intent.getBooleanExtra("isPlaying", false);
                Log.d(TAG, "Playback state changed, isPlaying=" + isPlaying);
                updatePlayPauseButton();
            } else if (PlayerActivity.ACTION_NEXT.equals(action)) {
                playNext();
            } else if (PlayerActivity.ACTION_PREVIOUS.equals(action)) {
                playPrevious();
            }
        }
    };
    
    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter();
        filter.addAction(MusicService.ACTION_PLAYBACK_STATE_CHANGED);
        filter.addAction(PlayerActivity.ACTION_NEXT);
        filter.addAction(PlayerActivity.ACTION_PREVIOUS);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(playbackReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(playbackReceiver, filter);
        }
    }
    
    @Override
    protected void onStop() {
        super.onStop();
        try {
            unregisterReceiver(playbackReceiver);
        } catch (IllegalArgumentException e) {
            // Receiver not registered
        }
    }
}
