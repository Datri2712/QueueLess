package com.queueless.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseUser;
import com.queueless.app.R;
import com.queueless.app.model.User;
import com.queueless.app.ui.auth.LoginActivity;
import com.queueless.app.utils.FirebaseHelper;
import com.queueless.app.utils.PrefsManager;

public class AdminProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvRole, tvCentersManaged, tvInitials;
    private MaterialButton btnEditProfile, btnChangePassword, btnLogout;

    private FirebaseHelper firebaseHelper;
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        firebaseHelper = FirebaseHelper.getInstance();
        prefsManager = PrefsManager.getInstance(this);

        initViews();
        setupToolbar();
        loadProfileData();
        setupListeners();
    }

    private void initViews() {
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvRole = findViewById(R.id.tvRole);
        tvCentersManaged = findViewById(R.id.tvCentersManaged);
        tvInitials = findViewById(R.id.tvInitials);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.my_profile);
        }
    }

    private void loadProfileData() {
        FirebaseUser currentUser = firebaseHelper.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        // Load user data from Firebase
        firebaseHelper.getUsersRef().child(currentUser.getUid()).get()
                .addOnSuccessListener(snapshot -> {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        displayUserData(user);
                    } else {
                        // Fallback to FirebaseAuth data
                        tvName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : getString(R.string.admin));
                        tvEmail.setText(currentUser.getEmail());
                        tvRole.setText(R.string.administrator);
                        updateInitials(currentUser.getDisplayName());
                    }
                })
                .addOnFailureListener(e -> {
                    tvName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : getString(R.string.admin));
                    tvEmail.setText(currentUser.getEmail());
                    tvRole.setText(R.string.administrator);
                    updateInitials(currentUser.getDisplayName());
                });

        // Count centers managed by this admin
        loadCentersCount(currentUser.getUid());
    }

    private void displayUserData(User user) {
        tvName.setText(user.getName());
        tvEmail.setText(user.getEmail());
        tvRole.setText(R.string.administrator);
        updateInitials(user.getName());
    }

    private void updateInitials(String name) {
        if (name != null && !name.isEmpty()) {
            String[] parts = name.split(" ");
            if (parts.length > 1) {
                tvInitials.setText(String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0));
            } else {
                tvInitials.setText(String.valueOf(name.charAt(0)));
            }
        } else {
            tvInitials.setText("A");
        }
    }

    private void loadCentersCount(String adminId) {
        firebaseHelper.getServiceCentersRef().orderByChild("adminId").equalTo(adminId)
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                        int count = (int) snapshot.getChildrenCount();
                        tvCentersManaged.setText(getString(R.string.centers_managed_count, count));
                    }

                    @Override
                    public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                        tvCentersManaged.setText(getString(R.string.centers_managed_count, 0));
                    }
                });
    }

    private void setupListeners() {
        btnEditProfile.setOnClickListener(v -> {
            // Would open edit profile screen
            Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show();
        });

        btnChangePassword.setOnClickListener(v -> {
            FirebaseUser user = firebaseHelper.getCurrentUser();
            if (user != null && user.getEmail() != null) {
                firebaseHelper.getAuth().sendPasswordResetEmail(user.getEmail())
                        .addOnSuccessListener(aVoid -> 
                            Toast.makeText(this, R.string.password_reset_sent, Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> 
                            Toast.makeText(this, R.string.error_sending_reset, Toast.LENGTH_SHORT).show());
            }
        });

        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void showLogoutConfirmation() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirmation)
                .setPositiveButton(R.string.logout, (dialog, which) -> logout())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void logout() {
        firebaseHelper.getAuth().signOut();
        prefsManager.clearAll();
        navigateToLogin();
    }

    private void navigateToLogin() {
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
