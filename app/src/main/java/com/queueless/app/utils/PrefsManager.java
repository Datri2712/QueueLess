package com.queueless.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    
    private static PrefsManager instance;
    private final SharedPreferences prefs;
    
    private PrefsManager(Context context) {
        prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    public static synchronized PrefsManager getInstance(Context context) {
        if (instance == null) {
            instance = new PrefsManager(context.getApplicationContext());
        }
        return instance;
    }
    
    public boolean isFirstLaunch() {
        return prefs.getBoolean(Constants.PREF_FIRST_LAUNCH, true);
    }
    
    public void setFirstLaunch(boolean firstLaunch) {
        prefs.edit().putBoolean(Constants.PREF_FIRST_LAUNCH, firstLaunch).apply();
    }
    
    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, true);
    }
    
    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, enabled).apply();
    }
    
    public boolean isSoundEnabled() {
        return prefs.getBoolean(Constants.PREF_SOUND_ENABLED, true);
    }
    
    public void setSoundEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_SOUND_ENABLED, enabled).apply();
    }
    
    public boolean isVibrationEnabled() {
        return prefs.getBoolean(Constants.PREF_VIBRATION_ENABLED, true);
    }
    
    public void setVibrationEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_VIBRATION_ENABLED, enabled).apply();
    }

    // Alias methods for compatibility
    public boolean isVibrateEnabled() {
        return isVibrationEnabled();
    }

    public void setVibrateEnabled(boolean enabled) {
        setVibrationEnabled(enabled);
    }

    // Generic getters/setters for flexibility
    public boolean getBoolean(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);
    }

    public void setBoolean(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    public String getString(String key, String defaultValue) {
        return prefs.getString(key, defaultValue);
    }

    public void setString(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }

    public int getInt(String key, int defaultValue) {
        return prefs.getInt(key, defaultValue);
    }

    public void setInt(String key, int value) {
        prefs.edit().putInt(key, value).apply();
    }
    
    public void clearAll() {
        prefs.edit().clear().apply();
    }
}
