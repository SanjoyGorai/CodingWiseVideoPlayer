package san.joy.gorai.codingwise.player.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;

import java.util.ArrayList;

import san.joy.gorai.codingwise.player.Adapters.VideoFilesAdapter;
import san.joy.gorai.codingwise.player.Models.MediaFiles;
import san.joy.gorai.codingwise.player.databinding.ActivityVideoFilesBinding;

public class VideoFilesActivity extends AppCompatActivity {

    ActivityVideoFilesBinding binding;
    private ArrayList<MediaFiles> videoFilesArrayList = new ArrayList<>();
    VideoFilesAdapter videoFilesAdapter;
    String folName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVideoFilesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        folName = getIntent().getStringExtra("folderName");
        getSupportActionBar().setTitle(folName);

        showVideoFiles();

    }

    private void showVideoFiles() {
        videoFilesArrayList = fetchMedia(folName);
        videoFilesAdapter = new VideoFilesAdapter(videoFilesArrayList, this);
        binding.videoFilesRv.setAdapter(videoFilesAdapter);
        binding.videoFilesRv.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        videoFilesAdapter.notifyDataSetChanged();
    }

    private ArrayList<MediaFiles> fetchMedia(String folName) {
        ArrayList<MediaFiles> videoFiles = new ArrayList<>();
        Uri uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        String sele = MediaStore.Video.Media.DATA + " like?";
        String[] seleArg = new String[]{"%" + folName + "%"};
        Cursor cursor= getContentResolver().query(uri,null,sele,seleArg,null);
        if (cursor != null && cursor.moveToNext()) {
            do {
                @SuppressLint("Range") String id = cursor.getString(cursor.getColumnIndex(MediaStore.Video.Media._ID));
                @SuppressLint("Range") String title = cursor.getString(cursor.getColumnIndex(MediaStore.Video.Media.TITLE));
                @SuppressLint("Range") String displayName = cursor.getString(cursor.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME));
                @SuppressLint("Range") String size = cursor.getString(cursor.getColumnIndex(MediaStore.Video.Media.SIZE));
                @SuppressLint("Range") String duration = cursor.getString(cursor.getColumnIndex(MediaStore.Video.Media.DURATION));
                @SuppressLint("Range") String path = cursor.getString(cursor.getColumnIndex(MediaStore.Video.Media.DATA));
                @SuppressLint("Range") String date_added = cursor.getString(cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED));

                MediaFiles mediaFiles = new MediaFiles(id, title, displayName, size, duration, path, date_added);
                videoFiles.add(mediaFiles);

            } while (cursor.moveToNext());
        }
        return videoFiles;
    }
}