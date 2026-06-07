package com.example.lab6opencv;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.opencv.android.OpenCVLoader;

public class MainActivity extends AppCompatActivity {

    private static final int IMAGE_REQUEST = 1;

    private ImageView imageView;
    private Bitmap selectedBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (OpenCVLoader.initDebug()) {
            Log.d("OpenCV", "OpenCV loaded successfully");
            Toast.makeText(this, "OpenCV loaded successfully", Toast.LENGTH_SHORT).show();
        } else {
            Log.d("OpenCV", "OpenCV load failed");
            Toast.makeText(this, "OpenCV load failed", Toast.LENGTH_SHORT).show();
        }

        imageView = findViewById(R.id.imageView);

        Button btnChooseImage = findViewById(R.id.btnChooseImage);
        Button btnRemoveShadow = findViewById(R.id.btnRemoveShadow);

        btnChooseImage.setOnClickListener(v -> chooseImage());

        btnRemoveShadow.setOnClickListener(v -> {
            if (selectedBitmap == null) {
                Toast.makeText(this, "Please choose an image first", Toast.LENGTH_SHORT).show();
                return;
            }

            ShadowRemovalFilter.removeShadow(selectedBitmap, result -> {
                imageView.setImageBitmap(result);
                Toast.makeText(this, "Shadow removed", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            try {
                Uri imageUri = data.getData();

                selectedBitmap = MediaStore.Images.Media.getBitmap(
                        this.getContentResolver(),
                        imageUri
                );

                imageView.setImageBitmap(selectedBitmap);

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Cannot load image", Toast.LENGTH_SHORT).show();
            }
        }
    }
}