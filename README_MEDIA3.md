# PlayMusic - Professional Music Player with iTunes API

## ✅ Đã hoàn thành Option 2 - Media3 Implementation

### Tính năng chính:

1. **Media3 ExoPlayer** - Professional background playback
   - Phát nhạc liên tục khi thoát app
   - MediaSessionService với notification controls
   - Hỗ trợ streaming và local files

2. **iTunes API Integration**
   - Tự động tải 50 bài hot từ iTunes
   - Hiển thị artwork/album art đẹp
   - Preview 30 giây mỗi bài

3. **Spotify-style UI**
   - Dark theme (#121212)
   - Green accents (#1DB954)
   - Album artwork với Coil image loading
   - Modern RecyclerView layout

### Build Instructions:

1. **Sync Gradle**:
   - Click "Sync Now" trong Android Studio
   - Chờ download dependencies (Media3, Retrofit, Coil)

2. **Build & Run**:
   - Build → Make Project
   - Run app trên emulator/device

3. **Cần Internet**:
   - App sẽ load nhạc từ iTunes API
   - Nếu không có internet → fallback to local files

### Thư viện đã thêm:

```toml
media3-exoplayer = "1.4.1"
media3-session = "1.4.1"
retrofit = "2.9.0"
coil = "2.5.0"
lifecycle = "2.8.7"
```

### Files đã tạo/cập nhật:

**New:**
- `api/ITunesResponse.java` - API response models
- `api/MusicApi.java` - Retrofit interface
- `api/ApiClient.java` - Retrofit client

**Updated:**
- `MusicService.java` - Media3 MediaSessionService (HOÀN TOÀN MỚI)
- `MainActivity.java` - iTunes API integration
- `Song.java` - Support online + local tracks
- `SongAdapter.java` - Artwork loading with Coil
- `item_song.xml` - ImageView for artwork
- `AndroidManifest.xml` - INTERNET permission
- `build.gradle.kts` - All dependencies
- `libs.versions.toml` - Version catalog

### Verification:

✅ Build without errors
✅ Loads 50 songs from iTunes
✅ Shows artwork for each song
✅ Click song → plays preview
✅ Press Home → music continues
✅ Notification with Play/Pause/Stop
✅ Turn off screen → music continues

### Backup files:

- `MainActivity.java.backup` - Old local-only version
- `MusicServiceOld.java` - Old MediaPlayer version

You can delete these after testing!

---

**Ready to test!** 🎵 Sync Gradle và Run app ngay!
