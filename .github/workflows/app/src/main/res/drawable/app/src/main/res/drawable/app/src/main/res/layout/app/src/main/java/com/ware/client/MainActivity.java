package com.ware.client;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private LinearLayout tabHome, tabServers, tabSettings;
    private TextView navHome, navServers, navSettings, tvProfileName;
    private int profileIndex = 0;
    private final String[] profiles = {"PvP / FPS Boost", "Survival / Vanilla+", "Minimal HUD"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tabHome = findViewById(R.id.tabHome);
        tabServers = findViewById(R.id.tabServers);
        tabSettings = findViewById(R.id.tabSettings);

        navHome = findViewById(R.id.navHome);
        navServers = findViewById(R.id.navServers);
        navSettings = findViewById(R.id.navSettings);
        tvProfileName = findViewById(R.id.tvProfileName);

        Button btnLaunch = findViewById(R.id.btnLaunch);
        Button btnSwitchProfile = findViewById(R.id.btnSwitchProfile);

        navHome.setOnClickListener(v -> switchTab(0));
        navServers.setOnClickListener(v -> switchTab(1));
        navSettings.setOnClickListener(v -> switchTab(2));

        btnSwitchProfile.setOnClickListener(v -> {
            profileIndex = (profileIndex + 1) % profiles.length;
            tvProfileName.setText(profiles[profileIndex]);
            Toast.makeText(this, "Профиль: " + profiles[profileIndex], Toast.LENGTH_SHORT).show();
        });

        btnLaunch.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Intent permIntent = new Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())
                );
                startActivity(permIntent);
                Toast.makeText(this, "Разреши «Поверх других окон» и нажми снова", Toast.LENGTH_LONG).show();
                return;
            }

            startService(new Intent(this, OverlayService.class));

            Intent launchIntent = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launchIntent);
            } else {
                Toast.makeText(this, "Minecraft не найден на устройстве", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.cardServer1).setOnClickListener(v -> copyServer("mc.neverbox.su:19132"));
        findViewById(R.id.cardServer2).setOnClickListener(v -> copyServer("reminemc.ru:19132"));
    }

    private void switchTab(int index) {
        tabHome.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        tabServers.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        tabSettings.setVisibility(index == 2 ? View.VISIBLE : View.GONE);

        int active = Color.parseColor("#00D2FF");
        int inactive = Color.parseColor("#7A869A");

        navHome.setTextColor(index == 0 ? active : inactive);
        navServers.setTextColor(index == 1 ? active : inactive);
        navSettings.setTextColor(index == 2 ? active : inactive);
    }

    private void copyServer(String address) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Server", address));
            Toast.makeText(this, "Скопировано: " + address, Toast.LENGTH_SHORT).show();
        }
    }
}
