package com.queueless.app.ui.user;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.queueless.app.R;
import com.queueless.app.utils.PrefsManager;

public class SettingsActivity extends AppCompatActivity {

    private SwitchMaterial switchNotifications, switchSound, switchVibration;
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.settings);
        }

        prefsManager = PrefsManager.getInstance(this);
        initViews();
        loadSettings();
    }

    private void initViews() {
        switchNotifications = findViewById(R.id.switchNotifications);
        switchSound = findViewById(R.id.switchSound);
        switchVibration = findViewById(R.id.switchVibration);

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setNotificationsEnabled(isChecked);
            switchSound.setEnabled(isChecked);
            switchVibration.setEnabled(isChecked);
        });

        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> 
                prefsManager.setSoundEnabled(isChecked));

        switchVibration.setOnCheckedChangeListener((buttonView, isChecked) -> 
                prefsManager.setVibrationEnabled(isChecked));
    }

    private void loadSettings() {
        boolean notificationsEnabled = prefsManager.isNotificationsEnabled();
        switchNotifications.setChecked(notificationsEnabled);
        switchSound.setChecked(prefsManager.isSoundEnabled());
        switchVibration.setChecked(prefsManager.isVibrationEnabled());
        
        switchSound.setEnabled(notificationsEnabled);
        switchVibration.setEnabled(notificationsEnabled);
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
