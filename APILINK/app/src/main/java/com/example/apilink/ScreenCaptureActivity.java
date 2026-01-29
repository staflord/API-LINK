package com.example.apilink;

import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ScreenCaptureActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Toast.makeText(this, "Запрос на захват экрана...", Toast.LENGTH_LONG).show();

        try {
            MediaProjectionManager mgr = (MediaProjectionManager)
                    getSystemService(MEDIA_PROJECTION_SERVICE);

            Intent captureIntent = mgr.createScreenCaptureIntent();
            startActivityForResult(captureIntent, 1001);
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1001) {
            if (resultCode == RESULT_OK) {
                Toast.makeText(this, "Захват экрана разрешен", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Захват экрана отменен", Toast.LENGTH_SHORT).show();
            }
            finish();
        }
    }
}