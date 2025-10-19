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

import san.joy.gorai.codingwise.player.Adapters.VideoFoldersAdapter;
import san.joy.gorai.codingwise.player.Models.MediaFiles;
import san.joy.gorai.codingwise.player.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;
    private ArrayList<MediaFiles> mediaFiles = new ArrayList<>();
    private final ArrayList<String> allFoldersList = new ArrayList<>();
    VideoFoldersAdapter videoFoldersAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        showFolders();

    }

    private void showFolders() {
        mediaFiles = fetchMedia();
        videoFoldersAdapter = new VideoFoldersAdapter(mediaFiles, allFoldersList, this);
        binding.videoRv.setAdapter(videoFoldersAdapter);
        binding.videoRv.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        videoFoldersAdapter.notifyDataSetChanged();
    }

    private ArrayList<MediaFiles> fetchMedia() {
        ArrayList<MediaFiles> mediaFilesArrayList = new ArrayList<>();
        Uri uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;

        Cursor cursor = getContentResolver().query(uri, null, null, null,
                null);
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
                int index = path.lastIndexOf("/");
                String sSt = path.substring(0, index);
                if (!allFoldersList.contains(sSt)) {
                    allFoldersList.add(sSt);
                }
                mediaFilesArrayList.add(mediaFiles);
            } while (cursor.moveToNext());
        }
        return mediaFilesArrayList;
    }
}