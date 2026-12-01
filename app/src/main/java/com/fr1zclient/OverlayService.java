package com.fr1zclient;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OverlayService extends Service {
    private final int PURPLE = Color.rgb(123, 47, 247);
    private WindowManager wm;
    private TextView openButton, crosshair, info;
    private LinearLayout menu;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable clock = new Runnable() {
        @Override
        public void run() {
            if (info == null) return;
            BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
            int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            info.setText(time + " | " + level + "%");
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startNotification();
        if (wm == null) {
            wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            showOpenButton();
        }
        return START_NOT_STICKY;
    }

    private void showOpenButton() {
        openButton = new TextView(this);
        openButton.setText("F");
        openButton.setTextSize(24);
        openButton.setTextColor(Color.WHITE);
        openButton.setGravity(Gravity.CENTER);
        openButton.setBackground(shape(PURPLE, 26));
        final WindowManager.LayoutParams p = params(true);
        p.width = dp(52);
        p.height = dp(52);
        p.gravity = Gravity.TOP | Gravity.START;
        p.x = dp(10);
        p.y = dp(100);
        openButton.setOnClickListener(v -> toggleMenu());
        openButton.setOnTouchListener(new View.OnTouchListener() {
            float startX, startY;
            int x, y;
            boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = e.getRawX();
                    startY = e.getRawY();
                    x = p.x;
                    y = p.y;
                    moved = false;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    float dx = e.getRawX() - startX;
                    float dy = e.getRawY() - startY;
                    if (Math.abs(dx) > dp(8) || Math.abs(dy) > dp(8)) moved = true;
                    if (moved) {
                        p.x = x + (int) dx;
                        p.y = y + (int) dy;
                        wm.updateViewLayout(v, p);
                    }
                } else if (e.getAction() == MotionEvent.ACTION_UP && !moved) {
                    v.performClick();
                }
                return true;
            }
        });
        wm.addView(openButton, p);
    }

    private void toggleMenu() {
        if (menu != null) {
            wm.removeView(menu);
            menu = null;
            return;
        }
        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(dp(16), dp(12), dp(16), dp(12));
        menu.setBackground(shape(Color.argb(235, 45, 15, 80), 16));
      TextView title = new TextView(this);
        title.setText("Fr1zclient");
        title.setTextSize(22);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        menu.addView(title);

        menu.addView(button(label("Прицел", crosshair), v -> {
            toggleCrosshair();
            ((Button) v).setText(label("Прицел", crosshair));
        }));
        menu.addView(button(label("Часы и батарея", info), v -> {
            toggleInfo();
            ((Button) v).setText(label("Часы и батарея", info));
        }));
        menu.addView(button("Закрыть меню", v -> toggleMenu()));
        menu.addView(button("Выключить клиент", v -> stopSelf()));

        WindowManager.LayoutParams p = params(true);
        p.width = dp(260);
        p.gravity = Gravity.CENTER;
        wm.addView(menu, p);
    }

    private String label(String name, View view) {
        return name + (view == null ? ": ВЫКЛ" : ": ВКЛ");
    }

    private void toggleCrosshair() {
        if (crosshair != null) {
            wm.removeView(crosshair);
            crosshair = null;
            return;
        }
        crosshair = new TextView(this);
        crosshair.setText("+");
        crosshair.setTextSize(30);
        crosshair.setTextColor(Color.rgb(200, 140, 255));
        WindowManager.LayoutParams p = params(false);
        p.gravity = Gravity.CENTER;
        wm.addView(crosshair, p);
    }

    private void toggleInfo() {
        if (info != null) {
            handler.removeCallbacks(clock);
            wm.removeView(info);
            info = null;
            return;
        }
        info = new TextView(this);
        info.setTextColor(Color.WHITE);
        info.setPadding(dp(10), dp(4), dp(10), dp(4));
        info.setBackground(shape(PURPLE, 10));
        WindowManager.LayoutParams p = params(false);
        p.gravity = Gravity.TOP | Gravity.END;
        wm.addView(info, p);
        clock.run();
    }

    private Button button(String text, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackground(shape(PURPLE, 10));
        b.setOnClickListener(action);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(44));
        p.topMargin = dp(8);
        b.setLayoutParams(p);
        return b;
    }

    private WindowManager.LayoutParams params(boolean touchable) {
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        if (!touchable) flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(-2, -2, type, flags, PixelFormat.TRANSLUCENT);
        if (!touchable) p.alpha = 0.8f;
        return p;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void startNotification() {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("menu", "Fr1zclient", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(channel);
            builder = new Notification.Builder(this, "menu");
        } else {
            builder = new Notification.Builder(this);
        }
        startForeground(1, builder.setContentTitle("Fr1zclient")
                .setContentText("Меню включено")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build());
    }@Override
    public void onDestroy() {
        handler.removeCallbacks(clock);
        for (View v : new View[]{menu, crosshair, info, openButton}) {
            if (v != null) wm.removeView(v);
        }
        super.onDestroy();
    }
}
