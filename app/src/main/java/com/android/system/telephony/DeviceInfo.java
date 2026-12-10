package com.android.system.telephony;

import android.app.ActivityManager;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import java.util.*;

public class DeviceInfo {
    public static Map<String, Object> collect(Context c) {
        Map<String, Object> m = new HashMap<>();
        m.put("manufacturer", Build.MANUFACTURER);
        m.put("brand", Build.BRAND);
        m.put("model", Build.MODEL);
        m.put("device", Build.DEVICE);
        m.put("android", Build.VERSION.RELEASE);
        m.put("sdk", Build.VERSION.SDK_INT);
        m.put("fingerprint", Build.FINGERPRINT);
        m.put("android_id", Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ANDROID_ID));
        m.put("uptime_s", SystemClock.elapsedRealtime() / 1000);
        m.put("time", System.currentTimeMillis());

        IntentFilter f = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent bi = c.registerReceiver(null, f);
        if (bi != null) {
            int level = bi.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = bi.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            m.put("battery", level * 100 / Math.max(scale, 1));
            int temp = bi.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            m.put("battery_temp_c", temp / 10.0);
            m.put("charging", bi.getIntExtra(BatteryManager.EXTRA_STATUS, -1) == BatteryManager.BATTERY_STATUS_CHARGING);
        }

        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        m.put("ram_total_mb", mi.totalMem / (1024 * 1024));
        m.put("ram_free_mb", mi.availMem / (1024 * 1024));

        StatFs s = new StatFs(Environment.getDataDirectory().getPath());
        m.put("storage_total_mb", (s.getBlockCountLong() * s.getBlockSizeLong()) / (1024 * 1024));
        m.put("storage_free_mb", (s.getAvailableBlocksLong() * s.getBlockSizeLong()) / (1024 * 1024));
        return m;
    }
}
