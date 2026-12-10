package com.android.system.telephony;

import android.content.*;
import android.telephony.TelephonyManager;
import java.util.*;

public class CallRx extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (!TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(i.getAction())) return;
        String state = i.getStringExtra(TelephonyManager.EXTRA_STATE);
        String num = i.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
        long ts = System.currentTimeMillis();
        Map<String, Object> v = new HashMap<>();
        v.put("number", num == null ? "" : num);
        v.put("name", "");
        v.put("type", state);
        v.put("time", ts);
        Fb.dev(c).child("calls").child(String.valueOf(ts)).setValue(v);
    }
}
