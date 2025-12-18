package com.queueless.app.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.model.User;
import com.queueless.app.utils.FirebaseHelper;

public class UserProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone, tvTokenCount;
    private FirebaseHelper firebaseHelper;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.my_profile);
        }

        firebaseHelper = FirebaseHelper.getInstance();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            uid = currentUser.getUid();
        }

        initViews();
        loadUserProfile();
        loadTokenCount();
    }

    private void initViews() {
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvTokenCount = findViewById(R.id.tvTokenCount);

        MaterialButton btnEditProfile = findViewById(R.id.btnEditProfile);
        MaterialButton btnSettings = findViewById(R.id.btnSettings);
        MaterialButton btnHelp = findViewById(R.id.btnHelp);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        btnEditProfile.setOnClickListener(v -> 
                startActivity(new Intent(this, EditProfileActivity.class)));
        btnSettings.setOnClickListener(v -> 
                startActivity(new Intent(this, SettingsActivity.class)));
        btnHelp.setOnClickListener(v -> 
                startActivity(new Intent(this, HelpSupportActivity.class)));
        btnLogout.setOnClickListener(v -> 
                startActivity(new Intent(this, LogoutConfirmActivity.class)));
    }

    private void loadUserProfile() {
        if (uid == null) return;

        firebaseHelper.getUsersRef().child(uid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        User user = snapshot.getValue(User.class);
                        if (user != null) {
                            tvName.setText(user.getName());
                            tvEmail.setText(user.getEmail());
                            tvPhone.setText(user.getPhone() != null ? user.getPhone() : "-");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadTokenCount() {
        if (uid == null) return;

        firebaseHelper.getUserTokensRef().child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long count = snapshot.getChildrenCount();
                        tvTokenCount.setText(String.valueOf(count));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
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
