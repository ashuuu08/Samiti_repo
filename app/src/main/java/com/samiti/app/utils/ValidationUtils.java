package com.samiti.app.utils;

import android.text.TextUtils;
import android.util.Patterns;

public class ValidationUtils {
    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidMobile(String mobile) {
        return !TextUtils.isEmpty(mobile) && mobile.matches("^[6-9]\\d{9}$");
    }

    public static boolean isNotEmpty(String value) {
        return !TextUtils.isEmpty(value != null ? value.trim() : "");
    }
}
