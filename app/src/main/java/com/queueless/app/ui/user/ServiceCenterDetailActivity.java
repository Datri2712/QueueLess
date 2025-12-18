package com.queueless.app.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.adapter.ServiceAdapter;
import com.queueless.app.model.Service;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.List;

public class ServiceCenterDetailActivity extends AppCompatActivity {

    private String centerId;
    private String centerName;
    private RecyclerView recyclerView;
    private ServiceAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private FirebaseHelper firebaseHelper;
    private List<Service> serviceList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_center_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        centerId = getIntent().getStringExtra(Constants.EXTRA_CENTER_ID);
        centerName = getIntent().getStringExtra(Constants.EXTRA_CENTER_NAME);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(centerName != null ? centerName : getString(R.string.services));
        }

        firebaseHelper = FirebaseHelper.getInstance();
        serviceList = new ArrayList<>();

        initViews();
        loadServices();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewServices);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ServiceAdapter(serviceList, (ServiceAdapter.OnItemClickListener) service -> {
            Intent intent = new Intent(ServiceCenterDetailActivity.this, BookTokenActivity.class);
            intent.putExtra(Constants.EXTRA_CENTER_ID, centerId);
            intent.putExtra(Constants.EXTRA_CENTER_NAME, centerName);
            intent.putExtra(Constants.EXTRA_SERVICE_ID, service.getServiceId());
            intent.putExtra(Constants.EXTRA_SERVICE_NAME, service.getName());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadServices() {
        if (centerId == null) return;

        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getServicesRef().child(centerId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        serviceList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            Service service = data.getValue(Service.class);
                            if (service != null && service.isActive()) {
                                serviceList.add(service);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        progressBar.setVisibility(View.GONE);

                        if (serviceList.isEmpty()) {
                            tvEmptyState.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            tvEmptyState.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                        tvEmptyState.setText(R.string.error_loading_services);
                        tvEmptyState.setVisibility(View.VISIBLE);
                    }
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
