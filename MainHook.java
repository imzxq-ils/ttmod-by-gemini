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
    public static String spoofCoins = "999.9K";
    public static String spoofSubs = "500.0K";
    public static String spoofLikes = "1.2M";

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals("com.ss.android.ugc.trill")
                && !lpparam.packageName.equals("com.zhiliaoapp.musically")) {
            return;
        }

        XposedBridge.log("VortexTT: hooked " + lpparam.packageName);

        XposedHelpers.findAndHookMethod(
                TelephonyManager.class,
                "getSimCountryIso",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        param.setResult(targetRegion.toLowerCase(Locale.ROOT));
                    }
                }
        );

        XposedHelpers.findAndHookMethod(
                TelephonyManager.class,
                "getNetworkCountryIso",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        param.setResult(targetRegion.toLowerCase(Locale.ROOT));
                    }
                }
        );

        XposedHelpers.findAndHookMethod(
                TextView.class,
                "setText",
                CharSequence.class,
                TextView.BufferType.class,
                boolean.class,
                int.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (!spoofEnabled || param.args[0] == null) return;
                        String raw = param.args[0].toString().trim();
                        if (raw.matches("^\\d+([.,]\\d+)?[KMBкМм]?$")) {
                            Object tag = ((TextView) param.thisObject).getTag();
                            if ("vortex_coins".equals(tag)) {
                                param.args[0] = spoofCoins;
                            } else if ("vortex_subs".equals(tag)) {
                                param.args[0] = spoofSubs;
                            } else if ("vortex_likes".equals(tag)) {
                                param.args[0] = spoofLikes;
                            }
                        }
                    }
                }
        );

        XposedHelpers.findAndHookMethod(
                Activity.class,
                "onCreate",
                Bundle.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        Activity act = (Activity) param.thisObject;
                        if (act.getClass().getName().contains("MainActivity")) {
                            GlassOverlayMenu.attachTo(act);
                        }
                    }
                }
        );
    }
}
