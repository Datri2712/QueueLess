package com.queueless.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.adapter.ServiceCenterAdapter;
import com.queueless.app.model.ServiceCenter;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.List;

public class QueueManagementActivity extends AppCompatActivity implements ServiceCenterAdapter.OnServiceCenterClickListener {

    private RecyclerView recyclerView;
    private LinearProgressIndicator progressIndicator;
    private TextView tvEmpty;

    private ServiceCenterAdapter adapter;
    private List<ServiceCenter> centerList;
    private FirebaseHelper firebaseHelper;
    private ValueEventListener centersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queue_management);

        firebaseHelper = FirebaseHelper.getInstance();

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadServiceCenters();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressIndicator = findViewById(R.id.progressIndicator);
        tvEmpty = findViewById(R.id.tvEmpty);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.queue_management);
        }
    }

    private void setupRecyclerView() {
        centerList = new ArrayList<>();
        adapter = new ServiceCenterAdapter(centerList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadServiceCenters() {
        progressIndicator.setVisibility(View.VISIBLE);

        centersListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                centerList.clear();
                for (DataSnapshot centerSnapshot : snapshot.getChildren()) {
                    ServiceCenter center = centerSnapshot.getValue(ServiceCenter.class);
                    if (center != null && center.isActive()) {
                        // Ensure center ID is set from snapshot key if not present
                        if (center.getId() == null) {
                            center.setId(centerSnapshot.getKey());
                        }
                        centerList.add(center);
                    }
                }
                adapter.notifyDataSetChanged();
                progressIndicator.setVisibility(View.GONE);
                updateEmptyState();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressIndicator.setVisibility(View.GONE);
                updateEmptyState();
            }
        };

        firebaseHelper.getServiceCentersRef().addValueEventListener(centersListener);
    }

    private void updateEmptyState() {
        if (centerList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onCenterClick(ServiceCenter serviceCenter) {
        Intent intent = new Intent(this, CallNextTokenActivity.class);
        intent.putExtra(Constants.EXTRA_CENTER_ID, serviceCenter.getId());
        intent.putExtra(Constants.EXTRA_CENTER_NAME, serviceCenter.getName());
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (centersListener != null) {
            firebaseHelper.getServiceCentersRef().removeEventListener(centersListener);
        }
    }
}
