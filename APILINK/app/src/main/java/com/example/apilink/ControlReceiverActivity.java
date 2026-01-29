package com.example.apilink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ControlReceiverActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_control_receiver);

        // Получаем sessionId
        String sessionId = getIntent().getStringExtra("SESSION_ID");

        TextView tvStatus = findViewById(R.id.tvCommandInfo);
        tvStatus.setText("📱 Режим удалённого управления\nСессия: " + (sessionId != null ? sessionId : "неизвестна"));

        Toast.makeText(this, "Готов к получению команд", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Toast.makeText(this, "Управление завершено", Toast.LENGTH_SHORT).show();
    }
}