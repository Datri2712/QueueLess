package com.queueless.app.utils;

public class Constants {
    
    // Firebase Database Paths
    public static final String DB_USERS = "users";
    public static final String DB_SERVICE_CENTERS = "service_centers";
    public static final String DB_SERVICES = "services";
    public static final String DB_QUEUES = "queues";
    public static final String DB_USER_TOKENS = "user_tokens";
    public static final String DB_NOTIFICATIONS = "notifications";
    public static final String DB_FEEDBACK = "feedback";
    
    // Token Status
    public static final String STATUS_WAITING = "waiting";
    public static final String STATUS_SERVING = "serving";
    public static final String STATUS_SERVED = "served";
    public static final String STATUS_CANCELLED = "cancelled";
    public static final String STATUS_CALLED = "called";
    
    // Token Status (alternative naming)
    public static final String TOKEN_STATUS_WAITING = "waiting";
    public static final String TOKEN_STATUS_CALLED = "called";
    public static final String TOKEN_STATUS_SERVING = "serving";
    public static final String TOKEN_STATUS_SERVED = "served";
    public static final String TOKEN_STATUS_COMPLETED = "completed";
    public static final String TOKEN_STATUS_CANCELLED = "cancelled";
    public static final String TOKEN_STATUS_NO_SHOW = "no_show";
    
    // User Roles
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";
    
    // Intent Extras
    public static final String EXTRA_CENTER_ID = "center_id";
    public static final String EXTRA_CENTER_NAME = "center_name";
    public static final String EXTRA_SERVICE_ID = "service_id";
    public static final String EXTRA_SERVICE_NAME = "service_name";
    public static final String EXTRA_TOKEN_ID = "token_id";
    public static final String EXTRA_TOKEN_NUMBER = "token_number";
    public static final String EXTRA_EDIT_MODE = "edit_mode";
    public static final String EXTRA_QUEUE_ID = "queue_id";
    public static final String EXTRA_USER_ID = "user_id";
    public static final String EXTRA_NOTIFICATION_ID = "notification_id";
    
    // SharedPreferences
    public static final String PREFS_NAME = "queueless_prefs";
    public static final String PREF_NOTIFICATIONS_ENABLED = "notifications_enabled";
    public static final String PREF_SOUND_ENABLED = "sound_enabled";
    public static final String PREF_VIBRATION_ENABLED = "vibration_enabled";
    public static final String PREF_FIRST_LAUNCH = "first_launch";
    public static final String PREF_USER_ROLE = "user_role";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_NAME = "user_name";
    public static final String PREF_USER_EMAIL = "user_email";
    
    // Notification Types
    public static final String NOTIFICATION_TYPE_TOKEN_CALLED = "token_called";
    public static final String NOTIFICATION_TYPE_TOKEN_ALMOST = "token_almost";
    public static final String NOTIFICATION_TYPE_QUEUE_UPDATE = "queue_update";
    public static final String NOTIFICATION_TYPE_SYSTEM = "system";
    public static final String NOTIFICATION_TYPE_PROMO = "promo";
    
    // Default Values
    public static final int DEFAULT_AVG_SERVICE_TIME = 10;
    public static final int DEFAULT_MAX_TOKENS_PER_DAY = 50;
    public static final int TOKENS_AHEAD_ALERT = 3;
    
    private Constants() {
    }
}
