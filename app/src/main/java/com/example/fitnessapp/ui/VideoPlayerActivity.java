package com.example.fitnessapp.ui;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.example.fitnessapp.R;

public class VideoPlayerActivity extends AppCompatActivity {

    public static final String EXTRA_VIDEO_URI = "VIDEO_URI";

    private ExoPlayer player;
    private PlayerView playerView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        TextView tvTitle = findViewById(R.id.tvVideoTitle);
        playerView = findViewById(R.id.playerView);

        String videoUri = getIntent().getStringExtra(EXTRA_VIDEO_URI);

        if (videoUri == null || videoUri.isEmpty()) {
            Toast.makeText(this, "Видео не найдено", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitle.setText("Просмотр видео");

        Log.d("VideoPlayerActivity", "Полученный videoUri = " + videoUri);

        Uri uri = Uri.parse(videoUri);

        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        MediaItem mediaItem = MediaItem.fromUri(uri);
        player.setMediaItem(mediaItem);

        player.addListener(new Player.Listener() {
            @Override
            public void onPlayerError(PlaybackException error) {
                Log.e("VideoPlayerActivity", "Ошибка ExoPlayer: " + error.getMessage(), error);
                Toast.makeText(
                        VideoPlayerActivity.this,
                        "Ошибка воспроизведения видео: " + error.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        player.prepare();
        player.setPlayWhenReady(true);
    }

    @Override
    protected void onStop() {
        super.onStop();
        releasePlayer();
    }

    private void releasePlayer() {
        if (player != null) {
            playerView.setPlayer(null);
            player.release();
            player = null;
        }
    }
}