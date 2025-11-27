package com.example.appmusic;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import coil.Coil;
import coil.request.ImageRequest;

public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_SONG = "song";
    public static final String ACTION_NEXT = "com.example.appmusic.ACTION_NEXT_FROM_UI";
    public static final String ACTION_PREVIOUS = "com.example.appmusic.ACTION_PREVIOUS_FROM_UI";
    
    private ImageView playerArtwork;
    private TextView playerTitle, playerArtist, currentTime, totalTime;
    private SeekBar seekBar, volumeBar;
    private ImageButton btnPlayPause, btnPrevious, btnNext, btnBack;
    private ImageButton btnLike, btnShuffle, btnRepeat;
    
    private Song currentSong;
    private Handler handler = new Handler();
    private boolean isPlaying = false;
    private boolean isShuffleOn = false;
    private boolean isRepeatOn = false;
    private boolean isLiked = false;
    private android.media.AudioManager audioManager;
    
    // Progress update runnable
    private Runnable updateProgressRunnable = new Runnable() {
        @Override
        public void run() {
            if (isPlaying && currentSong != null) {
                // Simulate progress (in real app, get from ExoPlayer)
                int currentProgress = seekBar.getProgress();
                if (currentProgress < 100) {
                    seekBar.setProgress(currentProgress + 1);
                    
                    // Update time display
                    int currentSeconds = (int) ((currentProgress / 100.0) * (currentSong.getDuration() / 1000));
                    currentTime.setText(formatTime(currentSeconds));
                }
                handler.postDelayed(this, 1000); // Update every second
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        // Initialize views
        playerArtwork = findViewById(R.id.playerArtwork);
        playerTitle = findViewById(R.id.playerTitle);
        playerArtist = findViewById(R.id.playerArtist);
        currentTime = findViewById(R.id.currentTime);
        totalTime = findViewById(R.id.totalTime);
        seekBar = findViewById(R.id.seekBar);
        volumeBar = findViewById(R.id.volumeBar);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);
        btnLike = findViewById(R.id.btnLike);
        btnShuffle = findViewById(R.id.btnShuffle);
        btnRepeat = findViewById(R.id.btnRepeat);

        // Get audio manager for volume control
        audioManager = (android.media.AudioManager) getSystemService(Context.AUDIO_SERVICE);
        
        // Set initial volume
        if (audioManager != null) {
            int maxVolume = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC);
            int currentVolume = audioManager.getStreamVolume(android.media.AudioManager.STREAM_MUSIC);
            volumeBar.setMax(maxVolume);
            volumeBar.setProgress(currentVolume);
        }

        // Get song from intent
        if (getIntent().hasExtra(EXTRA_SONG)) {
            currentSong = (Song) getIntent().getSerializableExtra(EXTRA_SONG);
            updateUI();
        }

        // Set up listeners
        btnBack.setOnClickListener(v -> finish());
        
        btnPlayPause.setOnClickListener(v -> {
            if (isPlaying) {
                pauseMusic();
            } else {
                resumeMusic();
            }
        });

        btnPrevious.setOnClickListener(v -> {
            sendBroadcast(new Intent(ACTION_PREVIOUS));
        });

        btnNext.setOnClickListener(v -> {
            sendBroadcast(new Intent(ACTION_NEXT));
        });
        
        // Like button
        btnLike.setOnClickListener(v -> {
            isLiked = !isLiked;
            updateLikeButton();
        });
        
        // Shuffle button
        btnShuffle.setOnClickListener(v -> {
            isShuffleOn = !isShuffleOn;
            updateShuffleButton();
        });
        
        // Repeat button
        btnRepeat.setOnClickListener(v -> {
            isRepeatOn = !isRepeatOn;
            updateRepeatButton();
        });
        
        // Volume control
        volumeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && audioManager != null) {
                    audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, progress, 0);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && currentSong != null) {
                    // Update time display when user drags
                    int seconds = (int) ((progress / 100.0) * (currentSong.getDuration() / 1000));
                    currentTime.setText(formatTime(seconds));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(updateProgressRunnable);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // TODO: Actually seek in ExoPlayer
                if (isPlaying) {
                    handler.post(updateProgressRunnable);
                }
            }
        });
        
        // Queue button
        findViewById(R.id.btnQueue).setOnClickListener(v -> {
            // Go back to main activity to see queue
            finish();
        });
        
        // Library button  
        findViewById(R.id.btnLibrary).setOnClickListener(v -> {
            // Go back to main activity to see library
            finish();
        });

        // Register broadcast receiver for playback updates
        IntentFilter filter = new IntentFilter();
        filter.addAction(MusicService.ACTION_PLAYBACK_STATE_CHANGED);
        filter.addAction(MusicService.ACTION_SONG_CHANGED);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(playbackReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(playbackReceiver, filter);
        }
    }

    private void updateUI() {
        if (currentSong == null) return;

        playerTitle.setText(currentSong.getTitle());
        playerArtist.setText(currentSong.getArtist());
        totalTime.setText(currentSong.getDisplayDuration());

        // Load artwork
        if (currentSong.getArtworkUrl() != null && !currentSong.getArtworkUrl().isEmpty()) {
            ImageRequest request = new ImageRequest.Builder(this)
                    .data(currentSong.getArtworkUrl())
                    .target(playerArtwork)
                    .build();
            Coil.imageLoader(this).enqueue(request);
        }

        isPlaying = true;
        updatePlayPauseButton();
        
        // Start progress updates
        handler.post(updateProgressRunnable);
    }
    
    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%d:%02d", minutes, secs);
    }

    private void pauseMusic() {
        Intent intent = new Intent(this, MusicService.class);
        intent.setAction(MusicService.ACTION_PAUSE);
        startService(intent);
        isPlaying = false;
        updatePlayPauseButton();
        handler.removeCallbacks(updateProgressRunnable);
    }

    private void resumeMusic() {
        Intent intent = new Intent(this, MusicService.class);
        intent.setAction(MusicService.ACTION_RESUME);
        startService(intent);
        isPlaying = true;
        updatePlayPauseButton();
        handler.post(updateProgressRunnable);
    }

    private void updatePlayPauseButton() {
        if (isPlaying) {
            btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
        } else {
            btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
        }
    }
    
    private void updateLikeButton() {
        if (isLiked) {
            btnLike.setImageResource(android.R.drawable.btn_star_big_on);
            btnLike.setColorFilter(0xFFFFD700); // Gold color
        } else {
            btnLike.setImageResource(android.R.drawable.btn_star_big_off);
            btnLike.setColorFilter(0xFFFFFFFF); // White color
        }
    }
    
    private void updateShuffleButton() {
        if (isShuffleOn) {
            btnShuffle.setColorFilter(0xFF1DB954); // Spotify green
        } else {
            btnShuffle.setColorFilter(0xFFFFFFFF); // White
        }
    }
    
    private void updateRepeatButton() {
        if (isRepeatOn) {
            btnRepeat.setColorFilter(0xFF1DB954); // Spotify green
        } else {
            btnRepeat.setColorFilter(0xFFB3B3B3); // Gray
        }
    }

    private BroadcastReceiver playbackReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (MusicService.ACTION_PLAYBACK_STATE_CHANGED.equals(action)) {
                isPlaying = intent.getBooleanExtra("isPlaying", false);
                updatePlayPauseButton();
                
                if (isPlaying) {
                    handler.post(updateProgressRunnable);
                } else {
                    handler.removeCallbacks(updateProgressRunnable);
                }
            } else if (MusicService.ACTION_SONG_CHANGED.equals(action)) {
                // Update UI when song changes
                String title = intent.getStringExtra("title");
                String artist = intent.getStringExtra("artist");
                String artworkUrl = intent.getStringExtra("artworkUrl");
                
                if (title != null) {
                    playerTitle.setText(title);
                    playerArtist.setText(artist != null ? artist : "");
                    
                    if (artworkUrl != null && !artworkUrl.isEmpty()) {
                        ImageRequest request = new ImageRequest.Builder(PlayerActivity.this)
                                .data(artworkUrl)
                                .target(playerArtwork)
                                .build();
                        Coil.imageLoader(PlayerActivity.this).enqueue(request);
                    }
                }
            }
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(playbackReceiver);
        } catch (IllegalArgumentException e) {
            // Already unregistered
        }
        handler.removeCallbacksAndMessages(null);
    }
}
