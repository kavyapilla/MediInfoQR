package com.example.mediinfoqr.utils;

import android.content.Context;

import com.cloudinary.android.MediaManager;

import java.util.HashMap;
import java.util.Map;

public class CloudinaryUploader {

    private static boolean initialized = false;

    public static void init(Context context) {
        if (initialized) return;

        Map<String, Object> config = new HashMap<>();
        config.put("cloud_name", "dwohzo6tg"); // 🔴 change
        config.put("secure", true);

        MediaManager.init(context, config);
        initialized = true;
    }
}
