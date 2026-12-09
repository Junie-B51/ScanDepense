package com.example.scandepenses;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.io.File;

public class ScannerActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_PERMISSIONS = 10;
    private static final String[] REQUIRED_PERMISSIONS = new String[]{Manifest.permission.CAMERA};

    private PreviewView viewFinder;
    private CameraManager cameraManager;

    private final ActivityResultLauncher<String> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    Intent intent = new Intent(ScannerActivity.this, OcrActivity.class);
                    intent.setData(uri);
                    startActivity(intent);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        viewFinder = findViewById(R.id.viewFinder);
        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView btnCapture = findViewById(R.id.btnCapture);
        ImageView btnGallery = findViewById(R.id.btnGallery);
        ImageView btnFlash = findViewById(R.id.btnFlash);

        cameraManager = new CameraManager();

        btnBack.setOnClickListener(v -> finish());

        // CORRECTION ICI : On appelle toggleFlash() sans paramètre
        btnFlash.setOnClickListener(v -> {
            cameraManager.toggleFlash();
        });

        btnCapture.setOnClickListener(v -> {
            Toast.makeText(this, "Capture en cours...", Toast.LENGTH_SHORT).show();
            cameraManager.takePhoto(this, new CameraManager.OnPhotoTakenListener() {
                @Override
                public void onSuccess(File photoFile) {
                    Intent intent = new Intent(ScannerActivity.this, OcrActivity.class);
                    intent.setData(Uri.fromFile(photoFile));
                    startActivity(intent);
                }

                @Override
                public void onError(String errorMessage) {
                    Toast.makeText(ScannerActivity.this, "Erreur : " + errorMessage, Toast.LENGTH_LONG).show();
                }
            });
        });

        btnGallery.setOnClickListener(v -> {
            filePickerLauncher.launch("*/*");
        });

        if (allPermissionsGranted()) {
            cameraManager.startCamera(this, this, viewFinder);
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS);
        }
    }

    private boolean allPermissionsGranted() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                cameraManager.startCamera(this, this, viewFinder);
            } else {
                Toast.makeText(this, "L'accès à la caméra est nécessaire.", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
}