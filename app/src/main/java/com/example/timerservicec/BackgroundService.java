package com.example.timerservicec;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

public class BackgroundService extends Service {

    private static final String CHANNEL_ID = "TimerChannel";
    private boolean isRunning = false;
    private Thread timerThread;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (!isRunning) {
            isRunning = true;
            startForeground(1, getNotification("Timer: 0s"));
            startTimer();
        }

        return START_STICKY;
    }

    private void startTimer() {

        timerThread = new Thread(() -> {
            int seconds = 0;

            while (isRunning) {
                try {
                    Thread.sleep(1000);
                    seconds++;

                    String content = "Timer: " + seconds + "s";
                    updateNotification(content);

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        timerThread.start();
    }

    private void updateNotification(String content) {
        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (manager != null) {
            manager.notify(1, getNotification(content));
        }
    }

    private Notification getNotification(String content) {

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Foreground Timer Service")
                .setContentText(content)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setOngoing(true)
                .build();
    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel serviceChannel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Timer Channel",
                            NotificationManager.IMPORTANCE_LOW
                    );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    @Override
    public void onDestroy() {
        isRunning = false;

        if (timerThread != null) {
            timerThread.interrupt();
        }

        stopForeground(true);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}