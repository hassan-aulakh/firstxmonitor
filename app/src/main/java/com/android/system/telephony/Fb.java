package com.android.system.telephony;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public final class Fb {
    private static final String TAG = "Fb";
    private static final String SP = "cfg_sp";
    private static final String K_DB  = "db_url";
    private static final String K_KEY = "api_key";
    private static final String K_APP = "app_id";

    private static boolean inited = false;
    private static String deviceId = null;
    private static String curDb = null;

    private static JSONObject loadAsset(Context c) {
        try (InputStream is = c.getAssets().open("config.json");
             BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return new JSONObject(sb.toString());
        } catch (Exception e) {
            Log.e(TAG, "asset read fail", e);
            return new JSONObject();
        }
    }

    public static String dbUrl(Context c) {
        SharedPreferences sp = c.getSharedPreferences(SP, Context.MODE_PRIVATE);
        String override = sp.getString(K_DB, null);
        if (override != null && !override.isEmpty()) return override;
        JSONObject j = loadAsset(c);
        return j.optString("db_url", "");
    }

    public static String apiKey(Context c) {
        SharedPreferences sp = c.getSharedPreferences(SP, Context.MODE_PRIVATE);
        String o = sp.getString(K_KEY, null);
        if (o != null && !o.isEmpty()) return o;
        return loadAsset(c).optString("api_key", "");
    }

    public static String appId(Context c) {
        SharedPreferences sp = c.getSharedPreferences(SP, Context.MODE_PRIVATE);
        String o = sp.getString(K_APP, null);
        if (o != null && !o.isEmpty()) return o;
        return loadAsset(c).optString("app_id", "");
    }

    public static String cfgToken(Context c) {
        return loadAsset(c).optString("cfg_token", "");
    }

    private static synchronized void initIfNeeded(Context c) {
        String url = dbUrl(c);
        if (url.isEmpty()) {
            Log.w(TAG, "no db_url configured");
            return;
        }
        if (inited && url.equals(curDb)) return;

        if (inited && !url.equals(curDb)) {
            for (FirebaseApp app : FirebaseApp.getApps(c)) app.delete();
            inited = false;
        }

        FirebaseApp.initializeApp(c, new FirebaseOptions.Builder()
            .setApplicationId(appId(c))
            .setApiKey(apiKey(c))
            .setDatabaseUrl(url)
            .build());

        curDb = url;
        inited = true;
    }

    public static DatabaseReference root(Context c) {
        initIfNeeded(c);
        return FirebaseDatabase.getInstance().getReference();
    }

    public static DatabaseReference dev(Context c) {
        return root(c).child("devices").child(deviceId(c));
    }

    public static String deviceId(Context c) {
        if (deviceId == null) {
            deviceId = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (deviceId == null) deviceId = "dev-" + System.currentTimeMillis();
        }
        return deviceId;
    }

    public static void applyOverride(Context c, String db, String api, String appId) {
        SharedPreferences.Editor e = c.getSharedPreferences(SP, Context.MODE_PRIVATE).edit();
        if (db != null && !db.isEmpty()) e.putString(K_DB, db);
        if (api != null && !api.isEmpty()) e.putString(K_KEY, api);
        if (appId != null && !appId.isEmpty()) e.putString(K_APP, appId);
        e.apply();
        inited = false;
    }

    public static void clearOverride(Context c) {
        c.getSharedPreferences(SP, Context.MODE_PRIVATE).edit().clear().apply();
        inited = false;
    }
}
