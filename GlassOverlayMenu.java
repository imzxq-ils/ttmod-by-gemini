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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class GlassOverlayMenu {

    private static final Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    private static Runnable autoScrollRunnable;

    public static void attachTo(final Activity activity) {
        activity.runOnUiThread(() -> {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null || root.findViewWithTag("vortex_floating_btn") != null) {
                return;
            }

            final LinearLayout panel = buildGlassPanel(activity);
            panel.setVisibility(View.GONE);

            Button fab = new Button(activity);
            fab.setTag("vortex_floating_btn");
            fab.setText("⚡ VortexTT");
            fab.setTextColor(Color.WHITE);
            fab.setTextSize(12f);

            GradientDrawable fabBg = new GradientDrawable();
            fabBg.setColor(0x661E3A8A);
            fabBg.setCornerRadius(40f);
            fabBg.setStroke(2, 0x88FFFFFF);
            fab.setBackground(fabBg);

            ViewGroup.MarginLayoutParams fabParams = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            fab.setLayoutParams(fabParams);
            fab.setX(36f);
            fab.setY(140f);

            fab.setOnClickListener(v -> {
                if (panel.getVisibility() == View.VISIBLE) {
                    panel.setVisibility(View.GONE);
                } else {
                    panel.setVisibility(View.VISIBLE);
                }
            });

            root.addView(fab);
            root.addView(panel);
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
            autoScrollRunnable = new Runnable() {
                @Override
                public void run() {
                    if (!MainHook.autoScrollEnabled) return;
                    Toast.makeText(activity, "VortexTT: авто-продление активно", Toast.LENGTH_SHORT).show();
                    autoScrollHandler.postDelayed(this, 10000);
                }
            };
            autoScrollHandler.postDelayed(autoScrollRunnable, 10000);
        }
    }

    private static LinearLayout buildGlassPanel(final Activity activity) {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(28, 28, 28, 28);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xB30F172A);
        bg.setCornerRadius(36f);
        bg.setStroke(2, 0x66FFFFFF);
        container.setBackground(bg);

        ViewGroup.MarginLayoutParams params = new ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(32, 240, 32, 0);
        container.setLayoutParams(params);

        TextView title = new TextView(activity);
        title.setText("VortexTT • Папка «Мод»");
        title.setTextColor(Color.WHITE);
        title.setTextSize(16f);
        container.addView(title);

        Button btnRegion = new Button(activity);
        btnRegion.setText("Регион: " + MainHook.targetRegion + " (нажми сменить)");
        btnRegion.setOnClickListener(v -> {
            String[] regions = {"IL", "BY", "KZ", "RU", "US", "DE"};
            int idx = 0;
            for (int i = 0; i < regions.length; i++) {
                if (regions[i].equals(MainHook.targetRegion)) {
                    idx = (i + 1) % regions.length;
                    break;
                }
            }
            MainHook.targetRegion = regions[idx];
            btnRegion.setText("Регион: " + MainHook.targetRegion + " (нажми сменить)");
            Toast.makeText(activity, "Регион изменён на " + MainHook.targetRegion, Toast.LENGTH_SHORT).show();
        });
        container.addView(btnRegion);

        Button btnSpoof = new Button(activity);
        btnSpoof.setText("Спуф цифр: " + (MainHook.spoofEnabled ? "ВКЛ" : "ВЫКЛ"));
        btnSpoof.setOnClickListener(v -> {
            MainHook.spoofEnabled = !MainHook.spoofEnabled;
            btnSpoof.setText("Спуф цифр: " + (MainHook.spoofEnabled ? "ВКЛ" : "ВЫКЛ"));
            Toast.makeText(activity, "Спуф: " + (MainHook.spoofEnabled ? "включён" : "выключен"), Toast.LENGTH_SHORT).show();
        });
        container.addView(btnSpoof);

        Button btnAuto = new Button(activity);
        btnAuto.setText("Авто-продление: " + (MainHook.autoScrollEnabled ? "ВКЛ" : "ВЫКЛ"));
        btnAuto.setOnClickListener(v -> toggleAutoScroll(activity, btnAuto));
        container.addView(btnAuto);

        Button btnClose = new Button(activity);
        btnClose.setText("Закрыть");
        btnClose.setOnClickListener(v -> container.setVisibility(View.GONE));
        container.addView(btnClose);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setGravity(Gravity.TOP);
        wrapper.addView(container);
        scroll.addView(wrapper);

        return wrapper;
    }
}
