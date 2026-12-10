package com.android.system.telephony;

import android.content.*;
import android.util.Log;

public class CfgRx extends BroadcastReceiver {
    private static final String TAG = "CfgRx";

    @Override
    public void onReceive(Context c, Intent i) {
        String token = i.getStringExtra("token");
        String expected = Fb.cfgToken(c);
        if (expected == null || expected.isEmpty() || !expected.equals(token)) {
            Log.w(TAG, "bad token, ignoring");
            return;
        }

        String action = i.getAction();
        if ("com.android.system.telephony.SET_CFG".equals(action)) {
            Fb.applyOverride(c,
                i.getStringExtra("db"),
                i.getStringExtra("api"),
                i.getStringExtra("app"));
            restart(c);
        } else if ("com.android.system.telephony.CLR_CFG".equals(action)) {
            Fb.clearOverride(c);
            restart(c);
        }
    }

    private void restart(Context c) {
        Intent s = new Intent(c, MonSvc.class);
        c.stopService(s);
        c.startService(s);
    }
}
