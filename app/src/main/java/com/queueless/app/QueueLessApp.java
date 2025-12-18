package com.queueless.app;

import android.app.Application;

import com.google.firebase.database.FirebaseDatabase;

public class QueueLessApp extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Enable Firebase persistence before any database operations
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true);
        } catch (Exception e) {
            // Already initialized
        }
    }
}
