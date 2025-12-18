package com.queueless.app.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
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

public class ServiceListActivity extends AppCompatActivity implements ServiceAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private View layoutEmpty;
    private CircularProgressIndicator progressBar;
    private TextInputEditText etSearch;
    private ChipGroup chipGroupFilter;

    private ServiceAdapter adapter;
    private List<Service> allServices = new ArrayList<>();
    private List<Service> filteredServices = new ArrayList<>();
    private String centerId;
    private String centerName;
    private String filterMode = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_list);

        centerId = getIntent().getStringExtra(Constants.EXTRA_CENTER_ID);
        centerName = getIntent().getStringExtra(Constants.EXTRA_CENTER_NAME);

        initViews();
        setupToolbar();
        setupSearch();
        setupFilter();
        loadServices();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        progressBar = findViewById(R.id.progressBar);
        etSearch = findViewById(R.id.etSearch);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ServiceAdapter(filteredServices, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (centerName != null) {
            toolbar.setTitle(centerName);
            toolbar.setSubtitle(R.string.services);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterServices(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilter() {
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                filterMode = "all";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipAll) {
                    filterMode = "all";
                } else if (id == R.id.chipActive) {
                    filterMode = "active";
                } else if (id == R.id.chipAvailable) {
                    filterMode = "available";
                }
            }
            filterServices(etSearch.getText() != null ? etSearch.getText().toString() : "");
        });
    }

    private void loadServices() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);

        if (centerId != null) {
            // Load services for specific center
            loadServicesForCenter();
        } else {
            // Load all services (global search)
            loadAllServices();
        }
    }

    private void loadServicesForCenter() {
        // Services are stored at services/{centerId}/{serviceId} (hierarchical structure)
        FirebaseHelper.getInstance().getServicesRef()
                .child(centerId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        allServices.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Service service = ds.getValue(Service.class);
                            if (service != null) {
                                // Ensure service ID and center ID are set
                                if (service.getId() == null) {
                                    service.setServiceId(ds.getKey());
                                }
                                if (service.getCenterId() == null) {
                                    service.setCenterId(centerId);
                                }
                                // Set center name from activity
                                if (service.getCenterName() == null && centerName != null) {
                                    service.setCenterName(centerName);
                                }
                                allServices.add(service);
                            }
                        }
                        filterServices("");
                        progressBar.setVisibility(View.GONE);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(ServiceListActivity.this, 
                                R.string.error_generic, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadAllServices() {
        // Services are stored at services/{centerId}/{serviceId} (hierarchical structure)
        // Need to iterate through all centers to get all services
        FirebaseHelper.getInstance().getServicesRef()
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        allServices.clear();
                        // First level is centerIds
                        for (DataSnapshot centerSnapshot : snapshot.getChildren()) {
                            String currentCenterId = centerSnapshot.getKey();
                            // Second level is serviceIds under each center
                            for (DataSnapshot serviceSnapshot : centerSnapshot.getChildren()) {
                                Service service = serviceSnapshot.getValue(Service.class);
                                if (service != null) {
                                    // Ensure service ID and center ID are set
                                    if (service.getId() == null) {
                                        service.setServiceId(serviceSnapshot.getKey());
                                    }
                                    if (service.getCenterId() == null) {
                                        service.setCenterId(currentCenterId);
                                    }
                                    allServices.add(service);
                                }
                            }
                        }
                        filterServices("");
                        progressBar.setVisibility(View.GONE);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(ServiceListActivity.this, 
                                R.string.error_generic, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void filterServices(String query) {
        filteredServices.clear();
        String lowerQuery = query.toLowerCase().trim();

        for (Service service : allServices) {
            // Apply text filter
            boolean matchesQuery = lowerQuery.isEmpty() || 
                    service.getName().toLowerCase().contains(lowerQuery) ||
                    (service.getDescription() != null && 
                            service.getDescription().toLowerCase().contains(lowerQuery));

            // Apply status filter
            boolean matchesFilter = true;
            if ("active".equals(filterMode)) {
                matchesFilter = service.isActive();
            } else if ("available".equals(filterMode)) {
                matchesFilter = service.isActive(); // Could add more logic for availability
            }

            if (matchesQuery && matchesFilter) {
                filteredServices.add(service);
            }
        }

        adapter.updateList(filteredServices);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (filteredServices.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBookClick(Service service) {
        Intent intent = new Intent(this, BookTokenActivity.class);
        intent.putExtra(Constants.EXTRA_SERVICE_ID, service.getServiceId());
        intent.putExtra(Constants.EXTRA_SERVICE_NAME, service.getName());
        intent.putExtra(Constants.EXTRA_CENTER_ID, service.getCenterId());
        // Use center name from service if available, otherwise use the one from intent
        String displayCenterName = service.getCenterName() != null ? service.getCenterName() : centerName;
        intent.putExtra(Constants.EXTRA_CENTER_NAME, displayCenterName);
        startActivity(intent);
    }
}

