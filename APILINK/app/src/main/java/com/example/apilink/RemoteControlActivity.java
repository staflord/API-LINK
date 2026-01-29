package com.example.apilink;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class RemoteControlActivity extends AppCompatActivity {

    private DatabaseReference controlRef;
    private String sessionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remote_control);

        // Получаем ID сессии
        sessionId = getIntent().getStringExtra("SESSION_ID");
        if (sessionId == null) {
            Toast.makeText(this, "Ошибка: нет ID сессии", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Настраиваем Firebase
        try {
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            controlRef = database.getReference("sessions").child(sessionId).child("control");
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка Firebase", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Находим кнопки
        Button btnBack = findViewById(R.id.btnBack);
        Button btnHome = findViewById(R.id.btnHome);
        Button btnRecent = findViewById(R.id.btnRecent);
        Button btnVolumeUp = findViewById(R.id.btnVolumeUp);
        Button btnVolumeDown = findViewById(R.id.btnVolumeDown);
        Button btnPower = findViewById(R.id.btnPower);
        Button btnExit = findViewById(R.id.btnExit);

        // Обработчики кнопок
        btnBack.setOnClickListener(v -> sendCommand("back"));
        btnHome.setOnClickListener(v -> sendCommand("home"));
        btnRecent.setOnClickListener(v -> sendCommand("recent"));
        btnVolumeUp.setOnClickListener(v -> sendCommand("volume_up"));
        btnVolumeDown.setOnClickListener(v -> sendCommand("volume_down"));
        btnPower.setOnClickListener(v -> sendCommand("power"));
        btnExit.setOnClickListener(v -> finish());

        Toast.makeText(this, "Режим управления активирован", Toast.LENGTH_SHORT).show();
    }

    private void sendCommand(String command) {
        if (controlRef == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("command", command);
        data.put("timestamp", System.currentTimeMillis());

        controlRef.setValue(data)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Команда отправлена: " + command, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка отправки", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Отправляем команду отключения
        sendCommand("disconnect");
    }
}