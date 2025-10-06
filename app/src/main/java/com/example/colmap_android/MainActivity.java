package com.example.colmap_android;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.widget.Button;
import android.widget.TextView;

import com.example.colmap_android.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    static {
        System.loadLibrary("colmap_android");
    }

    private ActivityMainBinding binding;
    private ActivityResultLauncher<Intent> folderPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        TextView tv = binding.sampleText;
        tv.setText(stringFromJNI());

        // basic folder pickup
        folderPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            Uri uri = data.getData();
                            if (uri != null) {
                                String path = getPathFromUri(uri);
                                tv.setText("Selected folder: " + path);
                                // Call JNI with path
                                processImagesFromJNI(path);
                            }
                        }
                    }
                }
            });

        Button selectFolderButton = binding.selectFolderButton;
        selectFolderButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            folderPickerLauncher.launch(intent);
        });
    }

    private String getPathFromUri(Uri uri) {
        String docId = DocumentsContract.getTreeDocumentId(uri);
        String[] split = docId.split(":");
        if (split.length >= 2 && "primary".equals(split[0])) {
            return Environment.getExternalStorageDirectory() + "/" + split[1];
        }
        return uri.toString();
    }

    /**
     * A native method that is implemented by the 'colmap_android' native library,
     * which is packaged with this application.
     */
    public native String stringFromJNI();

    /**
     * A native method to process images from the selected folder path.
     */
    public native void processImagesFromJNI(String path);
}