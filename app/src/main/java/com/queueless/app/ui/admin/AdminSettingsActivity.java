package com.queueless.app.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.queueless.app.R;
import com.queueless.app.ui.auth.LoginActivity;
import com.queueless.app.utils.FirebaseHelper;
import com.queueless.app.utils.PrefsManager;

public class AdminSettingsActivity extends AppCompatActivity {

    private SwitchMaterial switchNotifications, switchSound, switchVibrate, switchAutoCall;
    private PrefsManager prefsManager;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_settings);

        prefsManager = PrefsManager.getInstance(this);
        firebaseHelper = FirebaseHelper.getInstance();

        initViews();
        setupToolbar();
        loadSettings();
        setupListeners();
    }

    private void initViews() {
        switchNotifications = findViewById(R.id.switchNotifications);
        switchSound = findViewById(R.id.switchSound);
        switchVibrate = findViewById(R.id.switchVibrate);
        switchAutoCall = findViewById(R.id.switchAutoCall);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.settings);
        }
    }

    private void loadSettings() {
        switchNotifications.setChecked(prefsManager.isNotificationsEnabled());
        switchSound.setChecked(prefsManager.isSoundEnabled());
        switchVibrate.setChecked(prefsManager.isVibrateEnabled());
        switchAutoCall.setChecked(prefsManager.getBoolean("auto_call_next", false));
    }

    private void setupListeners() {
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setNotificationsEnabled(isChecked);
            switchSound.setEnabled(isChecked);
            switchVibrate.setEnabled(isChecked);
        });

        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> 
            prefsManager.setSoundEnabled(isChecked));

        switchVibrate.setOnCheckedChangeListener((buttonView, isChecked) -> 
            prefsManager.setVibrateEnabled(isChecked));

        switchAutoCall.setOnCheckedChangeListener((buttonView, isChecked) -> 
            prefsManager.setBoolean("auto_call_next", isChecked));

        // About
        findViewById(R.id.cardAbout).setOnClickListener(v -> showAboutDialog());

        // Privacy Policy
        findViewById(R.id.cardPrivacy).setOnClickListener(v -> openUrl("https://queueless.app/privacy"));

        // Terms
        findViewById(R.id.cardTerms).setOnClickListener(v -> openUrl("https://queueless.app/terms"));

        // Rate App
        findViewById(R.id.cardRate).setOnClickListener(v -> rateApp());

        // Clear Data
        findViewById(R.id.cardClearData).setOnClickListener(v -> showClearDataConfirmation());

        // Logout
        findViewById(R.id.cardLogout).setOnClickListener(v -> showLogoutConfirmation());
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_queueless)
                .setMessage(getString(R.string.about_message))
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, R.string.error_opening_link, Toast.LENGTH_SHORT).show();
        }
    }

    private void rateApp() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName()));
            startActivity(intent);
        } catch (Exception e) {
            openUrl("https://play.google.com/store/apps/details?id=" + getPackageName());
        }
    }

    private void showClearDataConfirmation() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.clear_local_data)
                .setMessage(R.string.clear_data_confirmation)
                .setPositiveButton(R.string.clear, (dialog, which) -> clearLocalData())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void clearLocalData() {
        prefsManager.clearAll();
        loadSettings();
        Toast.makeText(this, R.string.data_cleared, Toast.LENGTH_SHORT).show();
    }

    private void showLogoutConfirmation() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirmation)
                .setPositiveButton(R.string.logout, (dialog, which) -> logout())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void logout() {
        firebaseHelper.getAuth().signOut();
        prefsManager.clearAll();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
