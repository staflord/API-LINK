package com.example.apilink;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "APILINK";

    // Firebase
    private FirebaseDatabase database;
    private DatabaseReference sessionsRef;

    // UI элементы
    private Button btnCreateSession, btnJoinSession, btnStartCamera, btnStartScreen, btnRemoteControl;
    private EditText etSessionCode;
    private TextView tvStatus, tvCodeDisplay;

    // Данные сессии
    private String currentSessionId;
    private boolean isController = false;
    private boolean isConnected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "=== APILINK START ===");

        // Инициализация Firebase
        try {
            database = FirebaseDatabase.getInstance();
            database.setPersistenceEnabled(true);
            sessionsRef = database.getReference("sessions");
            Log.d(TAG, "Firebase initialized");

            // Тест подключения к Firebase
            testFirebaseConnection();

        } catch (Exception e) {
            Log.e(TAG, "Firebase init error: " + e.getMessage());
            showError("Firebase ошибка: " + e.getMessage());
            return;
        }

        // Находим все элементы UI
        initViews();

        // Установка обработчиков кликов
        setupClickListeners();
    }

    private void testFirebaseConnection() {
        DatabaseReference connectedRef = database.getReference(".info/connected");
        connectedRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Boolean connected = snapshot.getValue(Boolean.class);
                if (connected != null && connected) {
                    Log.d(TAG, "Firebase CONNECTED ✓");
                    runOnUiThread(() -> {
                        tvStatus.setText("✅ Firebase подключен\nГотов к работе");
                    });
                } else {
                    Log.d(TAG, "Firebase DISCONNECTED ✗");
                    runOnUiThread(() -> {
                        tvStatus.setText("❌ Firebase отключен\nПроверьте интернет");
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Firebase connection check failed");
            }
        });
    }

    private void initViews() {
        btnCreateSession = findViewById(R.id.btnCreateSession);
        btnJoinSession = findViewById(R.id.btnJoinSession);
        etSessionCode = findViewById(R.id.etCode);
        tvStatus = findViewById(R.id.tvStatus);
        tvCodeDisplay = findViewById(R.id.tvCodeDisplay);
        btnStartCamera = findViewById(R.id.btnStartCamera);
        btnStartScreen = findViewById(R.id.btnStartScreen);
        btnRemoteControl = findViewById(R.id.btnRemoteControl);

        // Начальный статус
        tvStatus.setText("Запуск приложения...");
        tvCodeDisplay.setVisibility(View.GONE);
        hideControlButtons();
    }

    private void setupClickListeners() {
        // 1. Создать сессию (Телефон №1)
        btnCreateSession.setOnClickListener(v -> {
            Log.d(TAG, "CREATE SESSION clicked");
            createSession();
        });

        // 2. Присоединиться (Телефон №2)
        btnJoinSession.setOnClickListener(v -> {
            Log.d(TAG, "JOIN SESSION clicked");
            joinSession();
        });

        // 3. Запустить камеру телефона №1
        btnStartCamera.setOnClickListener(v -> {
            if (isConnected && currentSessionId != null) {
                Log.d(TAG, "Sending CAMERA command");
                sessionsRef.child(currentSessionId).child("command").setValue("camera");
                showToast("📷 Команда отправлена: показать камеру");
            } else {
                showToast("❌ Нет подключения к сессии");
            }
        });

        // 4. Запустить экран телефона №2
        btnStartScreen.setOnClickListener(v -> {
            if (isConnected && currentSessionId != null) {
                Log.d(TAG, "Sending SCREEN command");
                sessionsRef.child(currentSessionId).child("command").setValue("screen");
                showToast("🖥️ Команда отправлена: захват экрана");
            } else {
                showToast("❌ Нет подключения к сессии");
            }
        });

        // 5. Управление телефоном №2
        btnRemoteControl.setOnClickListener(v -> {
            if (isConnected && currentSessionId != null && isController) {
                Log.d(TAG, "Starting remote control");
                startRemoteControl();
            } else {
                showToast("❌ Только создатель сессии может управлять");
            }
        });
    }

    private void createSession() {
        try {
            // Генерация уникального 4-значного кода
            currentSessionId = generateSessionCode();
            isController = true;

            Log.d(TAG, "Creating NEW session: " + currentSessionId);

            // Показываем код
            runOnUiThread(() -> {
                tvCodeDisplay.setText("🎮 КОД СЕССИИ:\n" + currentSessionId);
                tvCodeDisplay.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                tvCodeDisplay.setTextSize(32);
                tvCodeDisplay.setVisibility(View.VISIBLE);
                tvStatus.setText("Создание сессии...");
            });

            // Создаем данные сессии
            Map<String, Object> sessionData = new HashMap<>();
            sessionData.put("session_id", currentSessionId);
            sessionData.put("creator", "connected");
            sessionData.put("joiner", "waiting");
            sessionData.put("command", "");
            sessionData.put("status", "active");
            sessionData.put("created_at", System.currentTimeMillis());

            // Записываем в Firebase
            sessionsRef.child(currentSessionId).setValue(sessionData)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Session created successfully in Firebase");
                        isConnected = true;

                        runOnUiThread(() -> {
                            tvStatus.setText("✅ Сессия создана!\nКод: " + currentSessionId +
                                    "\nОжидаем подключения...");
                            showControlButtons();
                            showToast("🎮 Сессия создана! Код: " + currentSessionId);
                        });

                        // Устанавливаем слушатель
                        setupSessionListener();

                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to create session: " + e.getMessage());
                        runOnUiThread(() -> {
                            showToast("❌ Ошибка создания: " + e.getMessage());
                            tvStatus.setText("Ошибка создания сессии");
                        });
                    });

        } catch (Exception e) {
            Log.e(TAG, "Exception in createSession: " + e.getMessage());
            showToast("❌ Ошибка: " + e.getMessage());
        }
    }

    private String generateSessionCode() {
        return String.valueOf(1000 + (int)(Math.random() * 9000));
    }

    private void joinSession() {
        try {
            String inputCode = etSessionCode.getText().toString().trim();
            Log.d(TAG, "Attempting to join: " + inputCode);

            if (inputCode.length() != 4) {
                showToast("🔢 Введите 4 цифры");
                return;
            }

            runOnUiThread(() -> {
                tvStatus.setText("Поиск сессии " + inputCode + "...");
            });

            // Проверяем существование сессии
            sessionsRef.child(inputCode).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists()) {
                        Log.d(TAG, "Session does not exist");
                        runOnUiThread(() -> {
                            tvStatus.setText("❌ Сессия не найдена");
                            showToast("❌ Сессия " + inputCode + " не существует");
                        });
                        return;
                    }

                    // Проверяем активность сессии
                    String status = snapshot.child("status").getValue(String.class);
                    String creator = snapshot.child("creator").getValue(String.class);

                    if (!"active".equals(status) || !"connected".equals(creator)) {
                        Log.d(TAG, "Session is not active");
                        runOnUiThread(() -> {
                            tvStatus.setText("❌ Сессия неактивна");
                            showToast("❌ Создатель сессии отключился");
                        });
                        return;
                    }

                    // ВСЕ ПРОВЕРКИ ПРОЙДЕНЫ
                    currentSessionId = inputCode;
                    isController = false;

                    // Обновляем данные
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("joiner", "connected");
                    updates.put("last_activity", System.currentTimeMillis());

                    sessionsRef.child(currentSessionId).updateChildren(updates, (error, ref) -> {
                        if (error == null) {
                            Log.d(TAG, "Successfully joined session");
                            isConnected = true;

                            runOnUiThread(() -> {
                                tvCodeDisplay.setText("📱 ПОДКЛЮЧЕНО:\n" + currentSessionId);
                                tvCodeDisplay.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
                                tvCodeDisplay.setTextSize(28);
                                tvCodeDisplay.setVisibility(View.VISIBLE);

                                tvStatus.setText("📱 Подключено к сессии!\nКод: " + currentSessionId +
                                        "\nОжидаем команд...");

                                showToast("✅ Успешное подключение!");
                            });

                            // Устанавливаем слушатель
                            setupSessionListener();

                        } else {
                            Log.e(TAG, "Failed to join: " + error.getMessage());
                            runOnUiThread(() -> {
                                showToast("❌ Ошибка подключения");
                            });
                        }
                    });
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Database error: " + error.getMessage());
                    runOnUiThread(() -> {
                        showToast("❌ Ошибка базы данных");
                    });
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Exception in joinSession: " + e.getMessage());
            showToast("❌ Ошибка: " + e.getMessage());
        }
    }

    private void setupSessionListener() {
        if (currentSessionId == null || sessionsRef == null) return;

        sessionsRef.child(currentSessionId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.d(TAG, "Session deleted");
                    runOnUiThread(() -> {
                        tvStatus.setText("❌ Сессия удалена");
                        tvCodeDisplay.setVisibility(View.GONE);
                        hideControlButtons();
                        isConnected = false;
                        showToast("❌ Сессия удалена");
                    });
                    return;
                }

                try {
                    String creator = getStringValue(snapshot, "creator");
                    String joiner = getStringValue(snapshot, "joiner");
                    String command = getStringValue(snapshot, "command");

                    Log.d(TAG, "Update: creator=" + creator + ", joiner=" + joiner + ", command=" + command);

                    runOnUiThread(() -> {
                        if (isController) {
                            // Мы создатель
                            if ("connected".equals(joiner)) {
                                tvStatus.setText("✅ Управляющий\nКод: " + currentSessionId +
                                        "\nСтатус: Участник подключен ✅\nМожно отправлять команды!");
                            } else {
                                tvStatus.setText("✅ Управляющий\nКод: " + currentSessionId +
                                        "\nСтатус: Ожидаем подключения...");
                            }
                        } else {
                            // Мы подключившийся
                            if ("connected".equals(creator)) {
                                tvStatus.setText("📱 Управляемый\nКод: " + currentSessionId +
                                        "\nСтатус: Соединение активно ✅");
                            } else {
                                tvStatus.setText("📱 Управляемый\nКод: " + currentSessionId +
                                        "\nСтатус: Создатель отключился");
                            }

                            // Обрабатываем команды
                            if ("camera".equals(command)) {
                                Log.d(TAG, "Received CAMERA command");
                                sessionsRef.child(currentSessionId).child("command").setValue("");
                                startActivity(new Intent(MainActivity.this, CameraActivity.class));
                            } else if ("screen".equals(command)) {
                                Log.d(TAG, "Received SCREEN command");
                                sessionsRef.child(currentSessionId).child("command").setValue("");
                                startActivity(new Intent(MainActivity.this, ScreenCaptureActivity.class));
                            } else if ("control".equals(command)) {
                                Log.d(TAG, "Received CONTROL command");
                                sessionsRef.child(currentSessionId).child("command").setValue("");
                                startControlReceiver();
                            }
                        }
                    });

                } catch (Exception e) {
                    Log.e(TAG, "Error processing data: " + e.getMessage());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Listener cancelled: " + error.getMessage());
            }
        });
    }

    private void startRemoteControl() {
        if (currentSessionId == null) return;

        // Отправляем команду "control" чтобы телефон №2 запустил ControlReceiverActivity
        sessionsRef.child(currentSessionId).child("command").setValue("control");

        // Запускаем RemoteControlActivity
        Intent intent = new Intent(MainActivity.this, RemoteControlActivity.class);
        intent.putExtra("SESSION_ID", currentSessionId);
        startActivity(intent);
    }

    private void startControlReceiver() {
        Intent intent = new Intent(MainActivity.this, ControlReceiverActivity.class);
        intent.putExtra("SESSION_ID", currentSessionId);
        startActivity(intent);
    }

    private void showControlButtons() {
        runOnUiThread(() -> {
            if (isController) {
                btnStartCamera.setVisibility(View.VISIBLE);
                btnStartScreen.setVisibility(View.VISIBLE);
                btnRemoteControl.setVisibility(View.VISIBLE);
            } else {
                btnStartCamera.setVisibility(View.GONE);
                btnStartScreen.setVisibility(View.GONE);
                btnRemoteControl.setVisibility(View.GONE);
            }
        });
    }

    private void hideControlButtons() {
        runOnUiThread(() -> {
            btnStartCamera.setVisibility(View.GONE);
            btnStartScreen.setVisibility(View.GONE);
            btnRemoteControl.setVisibility(View.GONE);
        });
    }

    private String getStringValue(DataSnapshot snapshot, String key) {
        try {
            Object value = snapshot.child(key).getValue();
            return value != null ? value.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private void showToast(String message) {
        runOnUiThread(() -> {
            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }

    private void showError(String message) {
        runOnUiThread(() -> {
            Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
            tvStatus.setText(message);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "=== APILINK DESTROY ===");

        // Очищаем сессию
        if (currentSessionId != null && sessionsRef != null) {
            if (isController) {
                sessionsRef.child(currentSessionId).removeValue();
            } else {
                sessionsRef.child(currentSessionId).child("joiner").setValue("disconnected");
            }
        }
    }
}