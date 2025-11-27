package com.example.appmusic;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.session.MediaSession;
import androidx.media3.session.MediaSessionService;

import coil.Coil;
import coil.request.ImageRequest;
import coil.target.Target;
import coil.transform.RoundedCornersTransformation;

/**
 * MediaSessionService for background music playback using Media3 ExoPlayer
 */
public class MusicService extends MediaSessionService {

    private static final String TAG = "MusicService";
    
    public static final String ACTION_PLAY = "com.example.appmusic.ACTION_PLAY";
    public static final String ACTION_PAUSE = "com.example.appmusic.ACTION_PAUSE";
    public static final String ACTION_RESUME = "com.example.appmusic.ACTION_RESUME";
    public static final String ACTION_STOP = "com.example.appmusic.ACTION_STOP";
    public static final String ACTION_PLAYBACK_STATE_CHANGED = "com.example.appmusic.ACTION_PLAYBACK_STATE_CHANGED";
    public static final String ACTION_SONG_CHANGED = "com.example.appmusic.ACTION_SONG_CHANGED";
    
    public static final String EXTRA_FILE_PATH = "file_path";
    public static final String EXTRA_SONG_TITLE = "song_title";
    public static final String EXTRA_ARTIST = "artist";
    public static final String EXTRA_ARTWORK_URL = "artwork_url";
    
    private static final String CHANNEL_ID = "PlayMusicChannel";
    private static final int NOTIFICATION_ID = 1;
    
    private MediaSession mediaSession;
    private ExoPlayer player;
    private String currentSongTitle = "No song playing";
    private String currentArtist = "";
    private String currentArtworkUrl = "";
    private Bitmap currentArtwork = null;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service created");
        
        player = new ExoPlayer.Builder(this).build();
        
        player.addListener(new Player.Listener() {
            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                Log.d(TAG, "Playing state changed: " + isPlaying);
                updateNotification();
                broadcastPlaybackState(isPlaying);
            }
        });
        
        // Setup MediaSession with callback
        mediaSession = new MediaSession.Builder(this, player)
                .setCallback(new MediaSession.Callback() {
                    @Override
                    public MediaSession.ConnectionResult onConnect(
                            MediaSession session,
                            MediaSession.ControllerInfo controller) {
                        return MediaSession.Callback.super.onConnect(session, controller);
                    }
                })
                .build();
        
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            Log.d(TAG, "onStartCommand: action=" + action);
            
            switch (action) {
                case ACTION_PLAY:
                    String filePath = intent.getStringExtra(EXTRA_FILE_PATH);
                    String songTitle = intent.getStringExtra(EXTRA_SONG_TITLE);
                    String artist = intent.getStringExtra(EXTRA_ARTIST);
                    String artworkUrl = intent.getStringExtra(EXTRA_ARTWORK_URL);
                    if (filePath != null) {
                        playSong(filePath, 
                                songTitle != null ? songTitle : "Unknown", 
                                artist != null ? artist : "",
                                artworkUrl);
                    }
                    break;
                case ACTION_PAUSE:
                    Log.d(TAG, "Pausing playback");
                    if (player != null && player.isPlaying()) {
                        player.pause();
                        updateNotification();
                        broadcastPlaybackState(false);
                    }
                    break;
                case ACTION_RESUME:
                    Log.d(TAG, "Resuming playback");
                    if (player != null && !player.isPlaying()) {
                        player.play();
                        updateNotification();
                        broadcastPlaybackState(true);
                    }
                    break;
                case ACTION_STOP:
                    Log.d(TAG, "Stopping playback");
                    stopPlayback();
                    stopSelf();
                    break;
            }
        }
        return START_NOT_STICKY;
    }

    private void playSong(String uri, String title, String artist, String artworkUrl) {
        currentSongTitle = title;
        currentArtist = artist;
        currentArtworkUrl = artworkUrl;
        
        try {
            MediaMetadata metadata = new MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .build();
            
            MediaItem mediaItem = new MediaItem.Builder()
                    .setUri(uri)
                    .setMediaMetadata(metadata)
                    .build();
            
            player.setMediaItem(mediaItem);
            player.prepare();
            player.play();
            
            // Load artwork and show notification
            if (artworkUrl != null && !artworkUrl.isEmpty()) {
                loadArtworkAndNotify(artworkUrl);
            } else {
                startForeground(NOTIFICATION_ID, createNotification());
            }
            
            Log.d(TAG, "Playing: " + title);
            
            // Broadcast song changed
            Intent broadcastIntent = new Intent(ACTION_SONG_CHANGED);
            broadcastIntent.putExtra("title", title);
            broadcastIntent.putExtra("artist", artist);
            broadcastIntent.putExtra("artworkUrl", artworkUrl);
            sendBroadcast(broadcastIntent);
        } catch (Exception e) {
            Log.e(TAG, "Error: " + e.getMessage());
        }
    }
    
    private void loadArtworkAndNotify(String artworkUrl) {
        ImageRequest request = new ImageRequest.Builder(this)
                .data(artworkUrl)
                .size(512) // Notification large icon size
                .target(new Target() {
                    @Override
                    public void onStart(@Nullable android.graphics.drawable.Drawable placeholder) {
                        startForeground(NOTIFICATION_ID, createNotification());
                    }

                    @Override
                    public void onSuccess(@Nullable android.graphics.drawable.Drawable result) {
                        if (result != null) {
                            currentArtwork = drawableToBitmap(result);
                            updateNotification();
                        }
                    }

                    @Override
                    public void onError(@Nullable android.graphics.drawable.Drawable error) {
                        currentArtwork = null;
                        updateNotification();
                    }
                })
                .build();
        
        Coil.imageLoader(this).enqueue(request);
    }
    
    private Bitmap drawableToBitmap(android.graphics.drawable.Drawable drawable) {
        if (drawable instanceof android.graphics.drawable.BitmapDrawable) {
            return ((android.graphics.drawable.BitmapDrawable) drawable).getBitmap();
        }
        
        Bitmap bitmap = Bitmap.createBitmap(
                drawable.getIntrinsicWidth(),
                drawable.getIntrinsicHeight(),
                Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    private void stopPlayback() {
        if (player != null) {
            player.stop();
            player.clearMediaItems();
        }
        stopForeground(true);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Music Playback", NotificationManager.IMPORTANCE_LOW);
            channel.setShowBadge(false);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification() {
        Intent mainIntent = new Intent(this, MainActivity.class);
        mainIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent mainPendingIntent = PendingIntent.getActivity(
                this, 0, mainIntent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(currentSongTitle)
                .setContentText(currentArtist.isEmpty() ? "PlayMusic" : currentArtist)
                .setSubText("PlayMusic")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(mainPendingIntent)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setShowWhen(false)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
                .setAutoCancel(false);
        
        // Set artwork as large icon if available
        if (currentArtwork != null) {
            builder.setLargeIcon(currentArtwork);
        } else {
            builder.setLargeIcon(android.graphics.BitmapFactory.decodeResource(
                    getResources(), android.R.drawable.ic_media_play));
        }
        
        // Play/Pause - Main control
        if (player != null && player.isPlaying()) {
            Intent pauseIntent = new Intent(this, MusicService.class);
            pauseIntent.setAction(ACTION_PAUSE);
            PendingIntent pausePending = PendingIntent.getService(
                    this, 11, pauseIntent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            builder.addAction(android.R.drawable.ic_media_pause, "Pause", pausePending);
        } else {
            Intent resumeIntent = new Intent(this, MusicService.class);
            resumeIntent.setAction(ACTION_RESUME);
            PendingIntent resumePending = PendingIntent.getService(
                    this, 12, resumeIntent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            builder.addAction(android.R.drawable.ic_media_play, "Play", resumePending);
        }
        
        // Use compact view to show play/pause button
        builder.setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                .setShowActionsInCompactView(0)
                .setMediaSession(mediaSession.getSessionCompatToken()));
        
        return builder.build();
    }

    private void updateNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, createNotification());
        }
    }
    
    private void broadcastPlaybackState(boolean isPlaying) {
        Intent intent = new Intent(ACTION_PLAYBACK_STATE_CHANGED);
        intent.putExtra("isPlaying", isPlaying);
        sendBroadcast(intent);
    }

    @Nullable
    @Override
    public MediaSession onGetSession(MediaSession.ControllerInfo controllerInfo) {
        return mediaSession;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
        }
        if (mediaSession != null) {
            mediaSession.release();
        }
    }
}
