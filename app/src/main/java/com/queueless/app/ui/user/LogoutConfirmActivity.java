package com.queueless.app.ui.user;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.queueless.app.R;
import com.queueless.app.ui.auth.LoginActivity;
import com.queueless.app.utils.PrefsManager;

public class LogoutConfirmActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logout_confirm);

        MaterialButton btnYes = findViewById(R.id.btnYes);
        MaterialButton btnNo = findViewById(R.id.btnNo);

        btnYes.setOnClickListener(v -> performLogout());
        btnNo.setOnClickListener(v -> finish());
    }

    private void performLogout() {
        // Clear preferences
        PrefsManager prefsManager = PrefsManager.getInstance(this);
        prefsManager.clearAll();

        // Sign out from Firebase
        FirebaseAuth.getInstance().signOut();

        // Navigate to login
        Intent intent = new Intent(LogoutConfirmActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}
