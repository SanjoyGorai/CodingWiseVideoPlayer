package san.joy.gorai.codingwise.player.Adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.ArrayList;

import san.joy.gorai.codingwise.player.Activities.VideoPlayerActivity;
import san.joy.gorai.codingwise.player.Models.MediaFiles;
import san.joy.gorai.codingwise.player.R;
import san.joy.gorai.codingwise.player.databinding.VideoRvLayoutBinding;

public class VideoFilesAdapter extends RecyclerView.Adapter<VideoFilesAdapter.ViewHolder> {

    private ArrayList<MediaFiles> videoList;
    private Context context;

    public VideoFilesAdapter(ArrayList<MediaFiles> videoList, Context context) {
        this.videoList = videoList;
        this.context = context;
    }

    @NonNull
    @Override
    public VideoFilesAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.video_rv_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoFilesAdapter.ViewHolder holder, int position) {
        holder.videoTitle.setText(videoList.get(position).getDisplayName());
        String size = videoList.get(position).getSize();
        holder.vSize.setText(android.text.format.Formatter.formatFileSize(context, Long.parseLong(size)));
        double milise = Double.parseDouble(videoList.get(position).getDuration());
        holder.vDura.setText(time((long) milise));

        Glide.with(context).load(new File(videoList.get(position).getPath())).into(holder.videoThumbnail);


        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, VideoPlayerActivity.class);
            intent.putExtra("position", position);
            intent.putExtra("video_title", videoList.get(position).getDisplayName());
            Bundle bundle = new Bundle();
            bundle.putParcelableArrayList("videoArrayList", videoList);
            intent.putExtras(bundle);
            context.startActivity(intent);
        });

        holder.videoMenuMore.setOnClickListener(view -> {
            Toast.makeText(context, "Clicked", Toast.LENGTH_SHORT).show();

        });


    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        VideoRvLayoutBinding binding;
        TextView videoTitle, vSize, vDura, vRes;
        ImageView videoThumbnail, videoMenuMore;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            videoTitle = itemView.findViewById(R.id.videoTitle);
            videoThumbnail = itemView.findViewById(R.id.videoThumbnail);
            vSize = itemView.findViewById(R.id.video_size);
            vDura = itemView.findViewById(R.id.videoDuration);
            videoMenuMore = itemView.findViewById(R.id.video_menu_more);
            vRes = itemView.findViewById(R.id.resoluation);
        }
    }

    public String time(long l) {
        String vTime;
        int duration = (int) l;
        int hrs = duration / 3600 * 1000;
        int min = (duration / 60000) % 60000;
        int sec = (duration % 60000) / 1000;
        if (hrs > 0) {
            vTime = String.format("%02d:%02d:%02d", hrs, min, sec);
        } else {
            vTime = String.format("%02d:%02d", min, sec);
        }
        return vTime;
    }

}