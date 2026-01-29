package com.example.apilink;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

public class CameraService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("CameraService", "Сервис камеры запущен");
        // Здесь позже реализуем камеру
        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}