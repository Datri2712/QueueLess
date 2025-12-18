package com.queueless.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.model.ServiceCenter;
import com.queueless.app.model.User;
import com.queueless.app.ui.user.LogoutConfirmActivity;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvTotalCenters, tvTotalServices, tvActiveQueues, tvTodayTokens;
    private FirebaseHelper firebaseHelper;
    private String adminId;
    private List<ServiceCenter> serviceCenters = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.admin_dashboard);
        }

        firebaseHelper = FirebaseHelper.getInstance();
        adminId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        initViews();
        loadAdminInfo();
        loadStats();
        loadServiceCenters();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalCenters = findViewById(R.id.tvTotalCenters);
        tvTotalServices = findViewById(R.id.tvTotalServices);
        tvActiveQueues = findViewById(R.id.tvActiveQueues);
        tvTodayTokens = findViewById(R.id.tvTodayTokens);

        MaterialCardView cardManageCenters = findViewById(R.id.cardManageCenters);
        MaterialCardView cardManageServices = findViewById(R.id.cardManageServices);
        MaterialCardView cardQueueManagement = findViewById(R.id.cardQueueManagement);
        MaterialCardView cardCallNext = findViewById(R.id.cardCallNext);

        cardManageCenters.setOnClickListener(v -> 
                startActivity(new Intent(this, AddEditCenterActivity.class)));
        cardManageServices.setOnClickListener(v -> showCenterSelectionDialog(true));
        cardQueueManagement.setOnClickListener(v -> 
                startActivity(new Intent(this, QueueManagementActivity.class)));
        cardCallNext.setOnClickListener(v -> showCenterSelectionDialog(false));

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                return true;
            } else if (itemId == R.id.nav_queues) {
                startActivity(new Intent(this, QueueManagementActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, AdminProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void loadAdminInfo() {
        if (adminId == null) return;

        firebaseHelper.getUsersRef().child(adminId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        User admin = snapshot.getValue(User.class);
                        if (admin != null) {
                            tvWelcome.setText(getString(R.string.welcome_admin_format, admin.getName()));
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadStats() {
        // Load total centers count
        firebaseHelper.getServiceCentersRef()
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        tvTotalCenters.setText(String.valueOf(snapshot.getChildrenCount()));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        // Load services count
        firebaseHelper.getServicesRef()
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long count = 0;
                        for (DataSnapshot centerSnapshot : snapshot.getChildren()) {
                            count += centerSnapshot.getChildrenCount();
                        }
                        tvTotalServices.setText(String.valueOf(count));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        // Load queues count
        firebaseHelper.getQueuesRef()
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long count = 0;
                        for (DataSnapshot centerSnapshot : snapshot.getChildren()) {
                            count += centerSnapshot.getChildrenCount();
                        }
                        tvActiveQueues.setText(String.valueOf(count));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        // For today's tokens, we'd need a more complex query
        // For now, show placeholder
        tvTodayTokens.setText("0");
    }

    private void loadServiceCenters() {
        firebaseHelper.getServiceCentersRef()
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        serviceCenters.clear();
                        for (DataSnapshot centerSnapshot : snapshot.getChildren()) {
                            ServiceCenter center = centerSnapshot.getValue(ServiceCenter.class);
                            if (center != null && center.isActive()) {
                                // Ensure center ID is set from snapshot key if not present
                                if (center.getId() == null) {
                                    center.setId(centerSnapshot.getKey());
                                }
                                serviceCenters.add(center);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void showCenterSelectionDialog(boolean forServiceManagement) {
        if (serviceCenters.isEmpty()) {
            Toast.makeText(this, R.string.no_centers_available, Toast.LENGTH_SHORT).show();
            // Offer to create a center first
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.no_centers_available)
                    .setMessage(R.string.create_center_first)
                    .setPositiveButton(R.string.add_center, (dialog, which) -> 
                            startActivity(new Intent(this, AddEditCenterActivity.class)))
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return;
        }

        String[] centerNames = new String[serviceCenters.size()];
        for (int i = 0; i < serviceCenters.size(); i++) {
            centerNames[i] = serviceCenters.get(i).getName();
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.select_center)
                .setItems(centerNames, (dialog, which) -> {
                    ServiceCenter selectedCenter = serviceCenters.get(which);
                    Intent intent;
                    if (forServiceManagement) {
                        intent = new Intent(this, AddEditServiceActivity.class);
                    } else {
                        intent = new Intent(this, CallNextTokenActivity.class);
                    }
                    intent.putExtra(Constants.EXTRA_CENTER_ID, selectedCenter.getId());
                    intent.putExtra(Constants.EXTRA_CENTER_NAME, selectedCenter.getName());
                    startActivity(intent);
                })
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_settings) {
            startActivity(new Intent(this, AdminSettingsActivity.class));
            return true;
        } else if (itemId == R.id.action_logout) {
            startActivity(new Intent(this, LogoutConfirmActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
