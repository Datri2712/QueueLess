package com.queueless.app.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.model.User;
import com.queueless.app.utils.FirebaseHelper;

public class UserDashboardActivity extends AppCompatActivity {

    private FirebaseHelper firebaseHelper;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        firebaseHelper = FirebaseHelper.getInstance();
        
        setupToolbar();
        setupViews();
        setupBottomNavigation();
        loadUserData();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_notifications) {
                startActivity(new Intent(this, NotificationsActivity.class));
                return true;
            } else if (id == R.id.action_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            } else if (id == R.id.action_logout) {
                startActivity(new Intent(this, LogoutConfirmActivity.class));
                return true;
            }
            return false;
        });
    }

    private void setupViews() {
        tvWelcome = findViewById(R.id.tvWelcome);

        findViewById(R.id.cardBookToken).setOnClickListener(v -> 
                startActivity(new Intent(this, ServiceCenterListActivity.class)));
        
        findViewById(R.id.cardMyTokens).setOnClickListener(v -> 
                startActivity(new Intent(this, MyTokensActivity.class)));
        
        findViewById(R.id.cardLiveQueue).setOnClickListener(v -> 
                startActivity(new Intent(this, LiveQueueStatusActivity.class)));
        
        findViewById(R.id.cardNotifications).setOnClickListener(v -> 
                startActivity(new Intent(this, NotificationsActivity.class)));
        
        findViewById(R.id.cardFeedback).setOnClickListener(v -> 
                startActivity(new Intent(this, FeedbackActivity.class)));
        
        findViewById(R.id.cardHelp).setOnClickListener(v -> 
                startActivity(new Intent(this, HelpSupportActivity.class)));
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_tokens) {
                startActivity(new Intent(this, MyTokensActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, UserProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void loadUserData() {
        String userId = firebaseHelper.getCurrentUserId();
        if (userId == null) return;

        firebaseHelper.getUser(userId, new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null && user.getName() != null) {
                    tvWelcome.setText("Welcome, " + user.getName() + "!");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UserDashboardActivity.this, 
                        R.string.error_loading_data, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
    }
}
