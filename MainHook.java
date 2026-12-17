package com.vortextt.mod;

import android.app.Activity;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.widget.TextView;

import java.util.Locale;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    public static String targetRegion = "IL";
    public static boolean spoofEnabled = false;
    public static boolean autoScrollEnabled = false;
    public static int autoScrollIntervalMs = 8000;

    public static String spoofCoins = "999.9K";
    public static String spoofSubs = "500.0K";
    public static String spoofLikes = "1.2M";

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.ss.android.ugc.trill".equals(lpparam.packageName)
                && !"com.zhiliaoapp.musically".equals(lpparam.packageName)) {
            return;
        }

        XposedBridge.log("VortexTT: hooked package " + lpparam.packageName);

        hookRegion(lpparam);
        hookCountersSpoof(lpparam);
        hookActivityResume(lpparam);
    }

    private void hookRegion(final XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            XC_MethodHook countryHook = new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (targetRegion != null && !targetRegion.isEmpty()) {
                        param.setResult(targetRegion.toLowerCase(Locale.ROOT));
                    }
                }
            };

            XposedHelpers.findAndHookMethod(
                    TelephonyManager.class,
                    "getSimCountryIso",
                    countryHook
            );

            XposedHelpers.findAndHookMethod(
                    TelephonyManager.class,
                    "getNetworkCountryIso",
                    countryHook
            );
        } catch (Throwable t) {
            XposedBridge.log("VortexTT: region hook error: " + t.getMessage());
        }
    }

    private void hookCountersSpoof(final XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            XC_MethodHook textHook = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (!spoofEnabled || param.args == null || param.args.length == 0) {
                        return;
                    }
                    Object firstArg = param.args[0];
                    if (!(firstArg instanceof CharSequence)) {
                        return;
                    }

                    TextView tv = (TextView) param.thisObject;
                    if (tv == null || "vortex_ui".equals(tv.getTag())) {
                        return;
                    }

                    String text = firstArg.toString().trim();
                    if (text.isEmpty() || text.length() > 12) {
                        return;
                    }

                    // Проверяем, похоже ли значение на компактный счётчик (например: 12.4K, 1.8M, 450, 99)
                    if (!text.matches("^[0-9][0-9.,\\s]*[KMBTкКмМтТ]?$")) {
                        return;
                    }

                    Object tag = tv.getTag();
                    if ("vortex_coins".equals(tag)) {
                        param.args[0] = spoofCoins;
                    } else if ("vortex_subs".equals(tag)) {
                        param.args[0] = spoofSubs;
                    } else if ("vortex_likes".equals(tag)) {
                        param.args[0] = spoofLikes;
                    } else {
                        // Fallback для счётчиков без явного тега:
                        // подменяем только короткие числовые значения счётчиков с суффиксами K/M/B/тыс/млн
                        if (text.matches("^[0-9][0-9.,]*[KMBкКмМ]$")) {
                            param.args[0] = spoofLikes;
                        }
                    }
                }
            };

            XposedHelpers.findAndHookMethod(
                    TextView.class,
                    "setText",
                    CharSequence.class,
                    textHook
            );

            XposedHelpers.findAndHookMethod(
                    TextView.class,
                    "setText",
                    CharSequence.class,
                    TextView.BufferType.class,
                    boolean.class,
                    int.class,
                    textHook
            );
        } catch (Throwable t) {
            XposedBridge.log("VortexTT: spoof hook error: " + t.getMessage());
        }
    }

    private void hookActivityResume(final XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            XposedHelpers.findAndHookMethod(
                    Activity.class,
                    "onResume",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Activity act = (Activity) param.thisObject;
                            if (act == null || act.isFinishing() || act.isDestroyed()) {
                                return;
                            }
                            GlassOverlayMenu.attachTo(act);
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log("VortexTT: activity hook error: " + t.getMessage());
        }
    }
}
