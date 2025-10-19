package san.joy.gorai.codingwise.player.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import san.joy.gorai.codingwise.player.databinding.ActivityAllowAccessBinding;

public class AllowAccessActivity extends AppCompatActivity {

    ActivityAllowAccessBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAllowAccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.allowBtn.setOnClickListener(view -> {
            if (ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},1);
            }
        });

    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            for (int i = 0; i < permissions.length; i++) {
                String per = permissions[i];
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    boolean showRational = shouldShowRequestPermissionRationale(per);
                    if (!showRational) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(this);
                        builder.setTitle("Permission").setPositiveButton("",(dialogInterface, i1) -> {

                        }).setNegativeButton("",(dialogInterface, i1) -> {

                        }).create().show();

                    } else {
                        ActivityCompat.requestPermissions(this,new String[]
                                {Manifest.permission.WRITE_EXTERNAL_STORAGE},1);
                    }
                } else {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                }
            }
        }
    }
}