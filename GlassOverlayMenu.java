package com.vortextt.mod;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class GlassOverlayMenu {

    private static final Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    private static Runnable autoScrollRunnable;

    public static void attachTo(final Activity activity) {
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (!(root instanceof ViewGroup)) {
                return;
            }
            if (root.findViewWithTag("vortex_floating_btn") != null) {
                return;
            }

            final View panelContainer = buildGlassPanel(activity);
            panelContainer.setTag("vortex_glass_panel");
            panelContainer.setVisibility(View.GONE);

            Button fab = new Button(activity);
            fab.setTag("vortex_floating_btn");
            fab.setText("⚡ VortexTT");
            fab.setTextColor(Color.WHITE);
            fab.setTextSize(12f);
            fab.setAllCaps(false);

            GradientDrawable fabBg = new GradientDrawable();
            fabBg.setColor(0x991E3A8A);
            fabBg.setCornerRadius(44f);
            fabBg.setStroke(2, 0xAAFFFFFF);
            fab.setBackground(fabBg);

            FrameLayout.LayoutParams fabParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            fabParams.leftMargin = 32;
            fabParams.topMargin = 160;
            fab.setLayoutParams(fabParams);

            fab.setOnClickListener(v -> {
                if (panelContainer.getVisibility() == View.VISIBLE) {
                    panelContainer.setVisibility(View.GONE);
                } else {
                    panelContainer.setVisibility(View.VISIBLE);
                    panelContainer.bringToFront();
                    fab.bringToFront();
                }
            });

            root.addView(fab);
            root.addView(panelContainer);
            fab.bringToFront();
        });
    }

    private static void toggleAutoScroll(final Activity activity, final Button btnAuto) {
        MainHook.autoScrollEnabled = !MainHook.autoScrollEnabled;
        btnAuto.setText("Авто-продление: " + (MainHook.autoScrollEnabled ? "ВКЛ" : "ВЫКЛ"));

        if (autoScrollRunnable != null) {
            autoScrollHandler.removeCallbacks(autoScrollRunnable);
            autoScrollRunnable = null;
        }

        if (MainHook.autoScrollEnabled) {
            Toast.makeText(activity, "VortexTT: авто-продление включено", Toast.LENGTH_SHORT).show();
            autoScrollRunnable = new Runnable() {
                @Override
                public void run() {
                    if (!MainHook.autoScrollEnabled) {
                        return;
                    }
                    Toast.makeText(activity, "VortexTT: шаг авто-продления", Toast.LENGTH_SHORT).show();
                    autoScrollHandler.postDelayed(this, MainHook.autoScrollIntervalMs);
                }
            };
            autoScrollHandler.postDelayed(autoScrollRunnable, MainHook.autoScrollIntervalMs);
        } else {
            Toast.makeText(activity, "VortexTT: авто-продление выключено", Toast.LENGTH_SHORT).show();
        }
    }

    private static View buildGlassPanel(final Activity activity) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setTag("vortex_ui");

        FrameLayout.LayoutParams scrollParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        scrollParams.setMargins(28, 250, 28, 80);
        scroll.setLayoutParams(scrollParams);

        LinearLayout container = new LinearLayout(activity);
        container.setTag("vortex_ui");
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(32, 32, 32, 32);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xD90F172A);
        bg.setCornerRadius(38f);
        bg.setStroke(2, 0x88FFFFFF);
        container.setBackground(bg);

        TextView title = new TextView(activity);
        title.setTag("vortex_ui");
        title.setText("VortexTT • Liquid Glass Мод");
        title.setTextColor(Color.WHITE);
        title.setTextSize(17f);
        container.addView(title);

        TextView subtitle = new TextView(activity);
        subtitle.setTag("vortex_ui");
        subtitle.setText("Регион • Локальный спуф • Авто-продление");
        subtitle.setTextColor(0xFFCBD5E1);
        subtitle.setTextSize(12f);
        subtitle.setPadding(0, 4, 0, 18);
        container.addView(subtitle);

        final Button btnRegion = new Button(activity);
        btnRegion.setTag("vortex_ui");
        btnRegion.setAllCaps(false);
        btnRegion.setText("Регион: " + MainHook.targetRegion + " (нажми сменить)");
        btnRegion.setOnClickListener(v -> {
            String[] regions = {"IL", "BY", "KZ", "RU", "US", "DE"};
            int nextIdx = 0;
            for (int i = 0; i < regions.length; i++) {
                if (regions[i].equals(MainHook.targetRegion)) {
                    nextIdx = (i + 1) % regions.length;
                    break;
                }
            }
            MainHook.targetRegion = regions[nextIdx];
            btnRegion.setText("Регион: " + MainHook.targetRegion + " (нажми сменить)");
            Toast.makeText(activity, "Регион: " + MainHook.targetRegion, Toast.LENGTH_SHORT).show();
        });
        container.addView(btnRegion);

        final Button btnSpoof = new Button(activity);
        btnSpoof.setTag("vortex_ui");
        btnSpoof.setAllCaps(false);
        btnSpoof.setText("Спуф счётчиков: " + (MainHook.spoofEnabled ? "ВКЛ" : "ВЫКЛ"));
        btnSpoof.setOnClickListener(v -> {
            MainHook.spoofEnabled = !MainHook.spoofEnabled;
            btnSpoof.setText("Спуф счётчиков: " + (MainHook.spoofEnabled ? "ВКЛ" : "ВЫКЛ"));
            Toast.makeText(
                    activity,
                    "Спуф счётчиков: " + (MainHook.spoofEnabled ? "ВКЛ" : "ВЫКЛ"),
                    Toast.LENGTH_SHORT
            ).show();
        });
        container.addView(btnSpoof);

        final Button btnAuto = new Button(activity);
        btnAuto.setTag("vortex_ui");
        btnAuto.setAllCaps(false);
        btnAuto.setText("Авто-продление: " + (MainHook.autoScrollEnabled ? "ВКЛ" : "ВЫКЛ"));
        btnAuto.setOnClickListener(v -> toggleAutoScroll(activity, btnAuto));
        container.addView(btnAuto);

        Button btnClose = new Button(activity);
        btnClose.setTag("vortex_ui");
        btnClose.setAllCaps(false);
        btnClose.setText("Свернуть меню");
        btnClose.setOnClickListener(v -> scroll.setVisibility(View.GONE));
        container.addView(btnClose);

        scroll.addView(container);
        scroll.setForegroundGravity(Gravity.TOP);
        return scroll;
    }
}
