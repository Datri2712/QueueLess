package com.queueless.app.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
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

public class ServiceCenterListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ServiceCenterAdapter adapter;
    private List<ServiceCenter> centerList;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_center_list);

        setupToolbar();
        setupViews();
        loadServiceCenters();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        centerList = new ArrayList<>();
        adapter = new ServiceCenterAdapter(centerList, (ServiceCenterAdapter.OnItemClickListener) center -> {
            Intent intent = new Intent(this, ServiceCenterDetailActivity.class);
            intent.putExtra(Constants.EXTRA_CENTER_ID, center.getCenterId());
            intent.putExtra(Constants.EXTRA_CENTER_NAME, center.getName());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadServiceCenters() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        FirebaseHelper.getInstance().getActiveServiceCenters(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                centerList.clear();
                
                for (DataSnapshot data : snapshot.getChildren()) {
                    ServiceCenter center = data.getValue(ServiceCenter.class);
                    if (center != null) {
                        center.setCenterId(data.getKey());
                        centerList.add(center);
                    }
                }
                
                if (centerList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                tvEmpty.setText(R.string.error_loading_data);
                Toast.makeText(ServiceCenterListActivity.this, 
                        R.string.error_loading_data, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
