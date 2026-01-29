package com.example.apilink;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FirebaseTestActivity extends AppCompatActivity {

    private static final String TAG = "FIREBASE_TEST";
    private FirebaseDatabase database;
    private DatabaseReference testRef;
    private TextView tvLog;
    private Button btnTestWrite, btnTestRead;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        tvLog = findViewById(R.id.tvLog);
        btnTestWrite = findViewById(R.id.btnTestWrite);
        btnTestRead = findViewById(R.id.btnTestRead);

        logMessage("=== FIREBASE TEST START ===");

        try {
            // 1. Получаем экземпляр Firebase
            database = FirebaseDatabase.getInstance();
            logMessage("1. Firebase.getInstance() - OK");

            // 2. Получаем ссылку на тестовую запись
            testRef = database.getReference("test_connection");
            logMessage("2. database.getReference() - OK");

            // 3. Проверяем соединение с сервером
            DatabaseReference connectedRef = FirebaseDatabase.getInstance().getReference(".info/connected");
            connectedRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    Boolean connected = snapshot.getValue(Boolean.class);
                    if (connected != null && connected) {
                        logMessage("3. Firebase SERVER CONNECTED ✓");
                        Toast.makeText(FirebaseTestActivity.this, "Firebase подключен", Toast.LENGTH_SHORT).show();
                    } else {
                        logMessage("3. Firebase SERVER DISCONNECTED ✗");
                        Toast.makeText(FirebaseTestActivity.this, "Firebase отключен", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    logMessage("3. Firebase connection ERROR: " + error.getMessage());
                }
            });

        } catch (Exception e) {
            logMessage("FIREBASE INIT ERROR: " + e.getMessage());
            e.printStackTrace();
        }

        // Кнопка записи тестовых данных
        btnTestWrite.setOnClickListener(v -> {
            String timestamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
            String testData = "Test from app at " + timestamp;

            testRef.setValue(testData)
                    .addOnSuccessListener(aVoid -> {
                        logMessage("✓ Запись успешна: " + testData);
                        Toast.makeText(this, "Данные записаны", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        logMessage("✗ Ошибка записи: " + e.getMessage());
                        Toast.makeText(this, "Ошибка записи", Toast.LENGTH_SHORT).show();
                    });
        });

        // Кнопка чтения тестовых данных
        btnTestRead.setOnClickListener(v -> {
            testRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    String value = snapshot.getValue(String.class);
                    logMessage("✓ Прочитано: " + value);
                    Toast.makeText(FirebaseTestActivity.this, "Данные: " + value, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    logMessage("✗ Ошибка чтения: " + error.getMessage());
                }
            });
        });
    }

    private void logMessage(String message) {
        Log.d(TAG, message);
        runOnUiThread(() -> {
            tvLog.append("\n" + message);
        });
    }
}