package com.ware.client;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private View floatingView;
    private LinearLayout menuPanel;
    private boolean menuOpen = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        TextView btnIcon = new TextView(this);
        btnIcon.setText("W");
        btnIcon.setTextColor(Color.WHITE);
        btnIcon.setTextSize(18f);
        btnIcon.setGravity(Gravity.CENTER);

        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setColor(Color.parseColor("#151923"));
        iconBg.setCornerRadius(45f);
        iconBg.setStroke(3, Color.parseColor("#00D2FF"));
        btnIcon.setBackground(iconBg);

        btnIcon.setLayoutParams(new LinearLayout.LayoutParams(110, 110));

        menuPanel = new LinearLayout(this);
        menuPanel.setOrientation(LinearLayout.VERTICAL);
        menuPanel.setPadding(28, 24, 28, 24);
        menuPanel.setVisibility(View.GONE);

        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(Color.parseColor("#E60D0F14"));
        panelBg.setCornerRadius(28f);
        panelBg.setStroke(2, Color.parseColor("#7C4DFF"));
        menuPanel.setBackground(panelBg);

        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(480, LinearLayout.LayoutParams.WRAP_CONTENT);
        panelParams.topMargin = 14;
        menuPanel.setLayoutParams(panelParams);

        TextView title = new TextView(this);
        title.setText("WARE OVERLAY • 1.26.50");
        title.setTextColor(Color.parseColor("#00D2FF"));
        title.setTextSize(13f);
        menuPanel.addView(title);

        addToggle(menuPanel, "Keystrokes HUD");
        addToggle(menuPanel, "FPS & Ping");
        addToggle(menuPanel, "No Hurt Cam");

        TextView btnClose = new TextView(this);
        btnClose.setText("Закрыть оверлей");
        btnClose.setTextColor(Color.parseColor("#FF5252"));
        btnClose.setTextSize(13f);
        btnClose.setPadding(0, 20, 0, 4);
        btnClose.setOnClickListener(v -> stopSelf());
        menuPanel.addView(btnClose);

        root.addView(btnIcon);
        root.addView(menuPanel);
        floatingView = root;

        int layoutFlag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 40;
        params.y = 200;

        windowManager.addView(floatingView, params);

        btnIcon.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - initialTouchX);
                        int dy = (int) (event.getRawY() - initialTouchY);
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) moved = true;
                        params.x = initialX + dx;
                        params.y = initialY + dy;
                        windowManager.updateViewLayout(floatingView, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            menuOpen = !menuOpen;
                            menuPanel.setVisibility(menuOpen ? View.VISIBLE : View.GONE);
                        }
                        return true;
                }
                return false;
            }
        });
    }

    private void addToggle(LinearLayout parent, String name) {
        TextView item = new TextView(this);
        item.setText("○  " + name);
        item.setTextColor(Color.WHITE);
        item.setTextSize(14f);
        item.setPadding(0, 18, 0, 8);
        final boolean[] enabled = {false};
        item.setOnClickListener(v -> {
            enabled[0] = !enabled[0];
            item.setText((enabled[0] ? "●  " : "○  ") + name);
            item.setTextColor(enabled[0] ? Color.parseColor("#00E676") : Color.WHITE);
            Toast.makeText(this, name + (enabled[0] ? " ВКЛ" : " ВЫКЛ"), Toast.LENGTH_SHORT).show();
        });
        parent.addView(item);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null) windowManager.removeView(floatingView);
    }
                                }
