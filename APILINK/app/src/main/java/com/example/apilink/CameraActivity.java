package com.example.apilink;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CameraActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Минимальный layout
        Button btnBack = new Button(this);
        btnBack.setText("НАЗАД");
        btnBack.setOnClickListener(v -> finish());

        setContentView(btnBack);

        Toast.makeText(this, "📷 Камера телефона №1", Toast.LENGTH_LONG).show();
    }
}