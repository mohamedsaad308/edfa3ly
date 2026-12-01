package com.edfaaly.app.network;

import android.content.Context;
import android.content.SharedPreferences;

public class TokenManager {

    private static final String PREFS = "edfaaly_prefs";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER_TYPE = "user_type";
    private static final String KEY_DRIVER_CODE = "driver_short_code";

    private final SharedPreferences prefs;

    public TokenManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String userType, String driverShortCode) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_USER_TYPE, userType)
                .putString(KEY_DRIVER_CODE, driverShortCode)
                .apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getUserType() {
        return prefs.getString(KEY_USER_TYPE, null);
    }

    public String getDriverShortCode() {
        return prefs.getString(KEY_DRIVER_CODE, null);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
