package san.joy.gorai.codingwise.player.Activities;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.source.ConcatenatingMediaSource;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory;
import com.google.android.exoplayer2.util.Util;

import java.io.File;
import java.util.ArrayList;

import san.joy.gorai.codingwise.player.Models.MediaFiles;
import san.joy.gorai.codingwise.player.OnSwipeListener;
import san.joy.gorai.codingwise.player.R;
import san.joy.gorai.codingwise.player.databinding.ActivityVideoPlayerBinding;

public class VideoPlayerActivity extends AppCompatActivity implements View.OnClickListener {

    ActivityVideoPlayerBinding binding;
    //    SimpleExoPlayer simpleExoPlayer;
    ExoPlayer exoPlayer;
    int position;
    String title;
    ArrayList<MediaFiles> mVideoFiles = new ArrayList<>();
    ConcatenatingMediaSource concatenatingMediaSource;
    TextView videoTitle;
    ImageView prevBtn, nextBtn;
    private int device_width, device_height;
    boolean start = false;
    boolean left, right;
    private float baseX, baseY;
    boolean swipeMove = false;
    private long diffX, diffY;
    public static final int MINIMUM_DISTANCE = 100;
    boolean success = false;
    RelativeLayout control_hint_container;
    Button buttonNext;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setFullScreen();
        binding = ActivityVideoPlayerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        position = getIntent().getIntExtra("position", 11);
        title = getIntent().getStringExtra("video_title");
        mVideoFiles = getIntent().getExtras().getParcelableArrayList("videoArrayList");

        videoTitle = findViewById(R.id.videoTitleP);
        videoTitle.setText(title);

        findAllViewById();
        nextBtn.setOnClickListener(this);
        prevBtn.setOnClickListener(this);
        buttonNext.setOnClickListener(this);
        control_hint_container = findViewById(R.id.control_hint_container);

        playVideo();

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        device_width = displayMetrics.widthPixels;
        device_height = displayMetrics.heightPixels;

        binding.exoplayerView.setOnTouchListener(new OnSwipeListener(this) {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {

                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        start = true;
                        if (motionEvent.getX() < (device_width / 2)) {
                            left = true;
                            right = false;
                        } else if (motionEvent.getX() < (device_width / 2)) {
                            left = false;
                            right = true;
                        }
                        baseX = motionEvent.getX();
                        baseY = motionEvent.getY();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        swipeMove = true;
                        diffX = (long) Math.ceil(motionEvent.getX() - baseX);
                        diffY = (long) Math.ceil(motionEvent.getX() - baseY);
                        double brightnessSpeed = 0.01;
                        if (Math.abs(diffY) > MINIMUM_DISTANCE) {
                            start = true;
                            if (Math.abs(diffY) > Math.abs(diffX)) {
                                boolean value;
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                    value = android.provider.Settings.System.canWrite(getApplicationContext());
                                    if (value) {
                                        if (left) {
                                            Toast.makeText(VideoPlayerActivity.this, "left swipe", Toast.LENGTH_SHORT).show();
                                        } else if (right) {
                                            Toast.makeText(VideoPlayerActivity.this, "right swipe", Toast.LENGTH_SHORT).show();
                                        }
                                        success = true;
                                    } else {
                                        Toast.makeText(VideoPlayerActivity.this, "Allow wte", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                                        intent.setData(Uri.parse("package:" + getPackageName()));
                                        startActivityForResult(intent, 111);
                                    }
                                }
                            }
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                        swipeMove = false;
                        start = false;
                        break;
                }

                return super.onTouch(view, motionEvent);
            }

            @Override
            public void onDoubleTouch() {
                super.onDoubleTouch();
            }

            @Override
            public void onSingleTouch() {
                super.onSingleTouch();
            }
        });


    }

    private void findAllViewById() {
        nextBtn = findViewById(R.id.exo_next);
        prevBtn = findViewById(R.id.previous);
        buttonNext = findViewById(R.id.next_btn);
        control_hint_container = findViewById(R.id.control_hint_container);
    }

    private void playVideo() {
        String path = mVideoFiles.get(position).getPath();
        Uri uri = Uri.parse(path);
        exoPlayer = new ExoPlayer.Builder(this).build();
        DefaultDataSourceFactory defaultDataSourceFactory = new DefaultDataSourceFactory(this, Util.getUserAgent(this, "app"));
        concatenatingMediaSource = new ConcatenatingMediaSource();
        for (int i = 0; i < mVideoFiles.size(); i++) {
            new File(String.valueOf(mVideoFiles.get(i)));
            MediaSource mediaSource = new ProgressiveMediaSource.Factory(defaultDataSourceFactory).createMediaSource(MediaItem.fromUri(Uri.parse(String.valueOf(uri))));
            concatenatingMediaSource.addMediaSource(mediaSource);
        }
        binding.exoplayerView.setPlayer(exoPlayer);
        binding.exoplayerView.setKeepScreenOn(true);
        exoPlayer.prepare(concatenatingMediaSource);
        exoPlayer.seekTo(position, C.TIME_UNSET);
        playError();

    }

    private void playError() {
        exoPlayer.addListener(new Player.Listener() {
            @Override
            public void onPlayerErrorChanged(@Nullable PlaybackException error) {
                Player.Listener.super.onPlayerErrorChanged(error);
                Toast.makeText(VideoPlayerActivity.this, "Player Error", Toast.LENGTH_SHORT).show();
            }
        });
        exoPlayer.setPlayWhenReady(true);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (exoPlayer.isPlaying()) {
            exoPlayer.stop();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        exoPlayer.setPlayWhenReady(false);
        exoPlayer.getPlaybackState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        exoPlayer.setPlayWhenReady(true);
        exoPlayer.getPlaybackState();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        exoPlayer.setPlayWhenReady(true);
        exoPlayer.getPlaybackState();
    }

    private void setFullScreen() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.exo_next:
                try {
                    exoPlayer.pause();
                    position++;
                } catch (Exception e) {
                    Toast.makeText(this, "No Next", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.previous:
                try {
                    exoPlayer.pause();
                    position--;
                } catch (Exception e) {
                    Toast.makeText(this, "No Previous", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.next_btn:
//                control_hint_container.setVisibility(View.GONE);
                 break;


        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 111) {
            boolean value;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                value = android.provider.Settings.System.canWrite(getApplicationContext());
                if (value) {
                    success = true;
                } else {
                    Toast.makeText(this, "Not Granted", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}