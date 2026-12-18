package com.example.lsposedhook;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class EntryHook implements IXposedHookLoadPackage {
    private static final String TAG = "LSPosedHook";
    private static final Set<String> HOOKED_PACKAGES = ConcurrentHashMap.newKeySet();

    private static final String FAKE_OK =
            "{\"status\":true,\"data\":{\"token\":\"7476115504874c3cb5f347ef3a475ce7\","
            + "\"rng\":1797602415,\"ts\":\"1797621538000\",\"EXP\":\"2099-12-31 23:59:59\","
            + "\"loop\":\"JQ4e2kMe\",\"verml\":\"237958928\"},"
            + "\"ext\":{\"os\":\"0510818310\",\"bd\":\"3329698252\",\"bm\":\"0599539780\"}}";

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) {
        if (lpparam == null || lpparam.classLoader == null) return;
        String pkg = lpparam.packageName;
        if (!HOOKED_PACKAGES.add(pkg)) return;

        try {
            hookIntents(lpparam.classLoader, pkg);
            hookJsonObject(lpparam.classLoader, pkg);
            XposedBridge.log("[" + TAG + "] Installed hooks for " + pkg);
        } catch (Throwable t) {
            XposedBridge.log("[" + TAG + "] Failed for " + pkg + ": " + Log.getStackTraceString(t));
        }
    }

    private void hookIntents(ClassLoader cl, final String pkg) {
        XC_MethodHook blocker = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (param.args == null || param.args.length == 0) return;
                if (!(param.args[0] instanceof Intent)) return;
                Intent intent = (Intent) param.args[0];
                if (matchesTarget(intent)) {
                    XposedBridge.log("[" + TAG + "] Blocked intent in " + pkg + ": " + intent);
                    param.setResult(null);
                }
            }
        };

        tryHookMethod("android.content.ContextWrapper", cl, "startActivity",
                new Class<?>[]{Intent.class}, blocker);
        tryHookMethod("android.content.ContextWrapper", cl, "startActivity",
                new Class<?>[]{Intent.class, Bundle.class}, blocker);
        tryHookMethod("android.app.Activity", cl, "startActivity",
                new Class<?>[]{Intent.class}, blocker);
        tryHookMethod("android.app.Activity", cl, "startActivity",
                new Class<?>[]{Intent.class, Bundle.class}, blocker);
    }

    private void hookJsonObject(ClassLoader cl, final String pkg) {
        try {
            XposedHelpers.findAndHookConstructor(
                    "org.json.JSONObject",
                    cl,
                    String.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            if (param.args == null || param.args.length == 0) return;
                            Object arg0 = param.args[0];
                            if (!(arg0 instanceof String)) return;
                            String raw = (String) arg0;
                            if (raw.contains("\"status\"") && raw.contains("USER OR GAME NOT REGISTERED")) {
                                XposedBridge.log("[" + TAG + "] Rewrote JSONObject error in " + pkg);
                                param.args[0] = FAKE_OK;
                            }
                        }
                    });
        } catch (Throwable t) {
            XposedBridge.log("[" + TAG + "] JSONObject hook error: " + t.getMessage());
        }
    }

    private void tryHookMethod(String className, ClassLoader cl, String methodName,
                               Class<?>[] params, XC_MethodHook hook) {
        try {
            Object[] args = new Object[params.length + 1];
            System.arraycopy(params, 0, args, 0, params.length);
            args[params.length] = hook;
            XposedHelpers.findAndHookMethod(className, cl, methodName, args);
        } catch (Throwable t) {
            XposedBridge.log("[" + TAG + "] Skip " + className + "." + methodName + ": " + t.getMessage());
        }
    }

    private boolean matchesTarget(Intent intent) {
        if (intent == null) return false;
        try {
            StringBuilder sb = new StringBuilder();
            if (intent.getDataString() != null) sb.append(intent.getDataString()).append(' ');
            if (intent.getPackage() != null) sb.append(intent.getPackage()).append(' ');
            if (intent.getComponent() != null) sb.append(intent.getComponent().flattenToString()).append(' ');
            if (intent.getExtras() != null) sb.append(intent.getExtras().toString());
            String hay = sb.toString().toLowerCase(Locale.ROOT);
            return hay.contains("b2alvipepp") || hay.contains("t.me/b2alvipepp");
        } catch (Throwable ignored) {
            return false;
        }
    }
}
