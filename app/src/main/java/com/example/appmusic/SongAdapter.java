package com.example.appmusic;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import coil.Coil;
import coil.request.ImageRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying songs with artwork in a RecyclerView
 */
public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {

    private List<Song> songList;
    private OnSongClickListener listener;

    /**
     * Interface for handling song item clicks
     */
    public interface OnSongClickListener {
        void onSongClick(Song song, int position);
    }

    public SongAdapter(OnSongClickListener listener) {
        this.songList = new ArrayList<>();
        this.listener = listener;
    }

    /**
     * Update the song list and refresh the RecyclerView
     */
    public void setSongList(List<Song> songList) {
        this.songList = songList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_song, parent, false);
        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        Song song = songList.get(position);
        holder.bind(song, listener, position);
    }

    @Override
    public int getItemCount() {
        return songList.size();
    }

    /**
     * ViewHolder for song items with artwork support
     */
    static class SongViewHolder extends RecyclerView.ViewHolder {
        private ImageView artworkImageView;
        private TextView songTitleTextView;
        private TextView songDurationTextView;

        public SongViewHolder(@NonNull View itemView) {
            super(itemView);
            artworkImageView = itemView.findViewById(R.id.artworkImageView);
            songTitleTextView = itemView.findViewById(R.id.songTitleTextView);
            songDurationTextView = itemView.findViewById(R.id.songDurationTextView);
        }

        /**
         * Bind song data to the view with artwork loading
         */
        public void bind(final Song song, final OnSongClickListener listener, final int position) {
            songTitleTextView.setText(song.getTitle());
            
            // Display artist or duration
            String subtitle = song.getArtist();
            if (song.getDuration() > 0) {
                subtitle += " • " + song.getDisplayDuration();
            }
            songDurationTextView.setText(subtitle);
            
            // Load artwork using Coil
            if (song.getArtworkUrl() != null && !song.getArtworkUrl().isEmpty()) {
                ImageRequest request = new ImageRequest.Builder(itemView.getContext())
                        .data(song.getArtworkUrl())
                        .target(artworkImageView)
                        .placeholder(android.R.drawable.ic_media_play)
                        .error(android.R.drawable.ic_media_play)
                        .build();
                Coil.imageLoader(itemView.getContext()).enqueue(request);
            } else {
                artworkImageView.setImageResource(android.R.drawable.ic_media_play);
            }
            
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onSongClick(song, position);
                    }
                }
            });
        }
    }
}
