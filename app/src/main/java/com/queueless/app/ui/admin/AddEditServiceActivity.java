package com.queueless.app.ui.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.queueless.app.R;
import com.queueless.app.model.Service;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

public class AddEditServiceActivity extends AppCompatActivity {

    private TextInputLayout tilServiceName, tilDescription, tilAvgTime, tilMaxTokens;
    private TextInputEditText etServiceName, etDescription, etAvgTime, etMaxTokens;
    private MaterialCheckBox cbActive;
    private MaterialButton btnSave, btnDelete;

    private FirebaseHelper firebaseHelper;
    private String centerId;
    private String centerName;
    private String serviceId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_service);

        firebaseHelper = FirebaseHelper.getInstance();

        initViews();
        setupToolbar();
        checkEditMode();
        setupListeners();
    }

    private void initViews() {
        tilServiceName = findViewById(R.id.tilServiceName);
        tilDescription = findViewById(R.id.tilDescription);
        tilAvgTime = findViewById(R.id.tilAvgTime);
        tilMaxTokens = findViewById(R.id.tilMaxTokens);

        etServiceName = findViewById(R.id.etServiceName);
        etDescription = findViewById(R.id.etDescription);
        etAvgTime = findViewById(R.id.etAvgTime);
        etMaxTokens = findViewById(R.id.etMaxTokens);

        cbActive = findViewById(R.id.cbActive);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void checkEditMode() {
        centerId = getIntent().getStringExtra(Constants.EXTRA_CENTER_ID);
        centerName = getIntent().getStringExtra(Constants.EXTRA_CENTER_NAME);
        serviceId = getIntent().getStringExtra(Constants.EXTRA_SERVICE_ID);
        isEditMode = serviceId != null;

        if (centerId == null) {
            Toast.makeText(this, R.string.error_no_center, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (isEditMode) {
            setTitle(R.string.edit_service);
            btnDelete.setVisibility(android.view.View.VISIBLE);
            loadServiceData();
        } else {
            setTitle(R.string.add_service);
            btnDelete.setVisibility(android.view.View.GONE);
            // Set defaults
            etAvgTime.setText("15");
            etMaxTokens.setText("50");
        }
    }

    private void loadServiceData() {
        firebaseHelper.getServicesRef().child(centerId).child(serviceId).get()
                .addOnSuccessListener(snapshot -> {
                    Service service = snapshot.getValue(Service.class);
                    if (service != null) {
                        etServiceName.setText(service.getName());
                        etDescription.setText(service.getDescription());
                        etAvgTime.setText(String.valueOf(service.getAvgServiceTime()));
                        etMaxTokens.setText(String.valueOf(service.getMaxTokensPerDay()));
                        cbActive.setChecked(service.isActive());
                    }
                })
                .addOnFailureListener(e -> 
                    Toast.makeText(this, getString(R.string.error_loading_data), Toast.LENGTH_SHORT).show());
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveService());
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void saveService() {
        String name = etServiceName.getText() != null ? etServiceName.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String avgTimeStr = etAvgTime.getText() != null ? etAvgTime.getText().toString().trim() : "";
        String maxTokensStr = etMaxTokens.getText() != null ? etMaxTokens.getText().toString().trim() : "";
        boolean active = cbActive.isChecked();

        // Validation
        boolean hasError = false;

        if (TextUtils.isEmpty(name)) {
            tilServiceName.setError(getString(R.string.required_field));
            hasError = true;
        } else {
            tilServiceName.setError(null);
        }

        if (TextUtils.isEmpty(avgTimeStr)) {
            tilAvgTime.setError(getString(R.string.required_field));
            hasError = true;
        } else {
            tilAvgTime.setError(null);
        }

        if (hasError) return;

        btnSave.setEnabled(false);

        int avgTime;
        int maxTokens;
        try {
            avgTime = Integer.parseInt(avgTimeStr);
            maxTokens = TextUtils.isEmpty(maxTokensStr) ? 50 : Integer.parseInt(maxTokensStr);
        } catch (NumberFormatException e) {
            btnSave.setEnabled(true);
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        if (serviceId == null) {
            serviceId = firebaseHelper.getServicesRef().child(centerId).push().getKey();
        }

        Service service = new Service();
        service.setId(serviceId);
        service.setCenterId(centerId);
        service.setCenterName(centerName); // Store center name for easy retrieval
        service.setName(name);
        service.setDescription(description);
        service.setAvgServiceTime(avgTime);
        service.setMaxTokensPerDay(maxTokens);
        service.setActive(active);

        firebaseHelper.getServicesRef().child(centerId).child(serviceId).setValue(service)
                .addOnSuccessListener(aVoid -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, R.string.service_saved, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, getString(R.string.error_saving) + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmation() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_service)
                .setMessage(R.string.delete_service_confirmation)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteService())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteService() {
        if (serviceId == null || centerId == null) return;

        firebaseHelper.getServicesRef().child(centerId).child(serviceId).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, R.string.service_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> 
                    Toast.makeText(this, getString(R.string.error_deleting) + e.getMessage(), Toast.LENGTH_SHORT).show());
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
