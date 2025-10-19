package san.joy.gorai.codingwise.player.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import san.joy.gorai.codingwise.player.Activities.VideoFilesActivity;
import san.joy.gorai.codingwise.player.Models.MediaFiles;
import san.joy.gorai.codingwise.player.R;
import san.joy.gorai.codingwise.player.databinding.FolderRvLayoutBinding;

public class VideoFoldersAdapter extends RecyclerView.Adapter<VideoFoldersAdapter.ViewHolder> {

    private ArrayList<MediaFiles> mediaFiles;
    private ArrayList<String> folderPath;
    private Context context;

    public VideoFoldersAdapter(ArrayList<MediaFiles> mediaFiles, ArrayList<String> folderPath, Context context) {
        this.mediaFiles = mediaFiles;
        this.folderPath = folderPath;
        this.context = context;
    }

    @NonNull
    @Override
    public VideoFoldersAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.folder_rv_layout,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoFoldersAdapter.ViewHolder holder, int position) {
        int indexPath = folderPath.get(position).lastIndexOf("/");
        String nameOfFolder = folderPath.get(position).substring(indexPath+1);
        holder.folder_name.setText(nameOfFolder);
        holder.folder_path.setText(folderPath.get(position));


        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, VideoFilesActivity.class);
            intent.putExtra("folderName",nameOfFolder);
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return folderPath.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        FolderRvLayoutBinding binding;
        TextView folder_name, folder_path;
        ImageView folderMenuMore;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            folder_name = itemView.findViewById(R.id.folder_name);
            folder_path = itemView.findViewById(R.id.folderPath);
            folderMenuMore = itemView.findViewById(R.id.folder_menu_more);
        }
    }
}
