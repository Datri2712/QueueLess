package com.queueless.app.ui.admin;

import android.content.Intent;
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
import com.queueless.app.model.ServiceCenter;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

public class AddEditCenterActivity extends AppCompatActivity {

    private TextInputLayout tilCenterName, tilLocation, tilDescription, tilAddress, tilPhone, tilEmail;
    private TextInputEditText etCenterName, etLocation, etDescription, etAddress, etPhone, etEmail;
    private MaterialCheckBox cbActive;
    private MaterialButton btnSave, btnAddService, btnDelete;

    private FirebaseHelper firebaseHelper;
    private String centerId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_center);

        firebaseHelper = FirebaseHelper.getInstance();

        initViews();
        setupToolbar();
        checkEditMode();
        setupListeners();
    }

    private void initViews() {
        tilCenterName = findViewById(R.id.tilCenterName);
        tilLocation = findViewById(R.id.tilLocation);
        tilDescription = findViewById(R.id.tilDescription);
        tilAddress = findViewById(R.id.tilAddress);
        tilPhone = findViewById(R.id.tilPhone);
        tilEmail = findViewById(R.id.tilEmail);

        etCenterName = findViewById(R.id.etCenterName);
        etLocation = findViewById(R.id.etLocation);
        etDescription = findViewById(R.id.etDescription);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);

        cbActive = findViewById(R.id.cbActive);
        btnSave = findViewById(R.id.btnSave);
        btnAddService = findViewById(R.id.btnAddService);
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
        isEditMode = centerId != null;

        if (isEditMode) {
            setTitle(R.string.edit_center);
            btnAddService.setEnabled(true);
            btnDelete.setVisibility(android.view.View.VISIBLE);
            loadCenterData();
        } else {
            setTitle(R.string.add_center);
            btnAddService.setEnabled(false);
            btnDelete.setVisibility(android.view.View.GONE);
        }
    }

    private void loadCenterData() {
        firebaseHelper.getServiceCentersRef().child(centerId).get()
                .addOnSuccessListener(snapshot -> {
                    ServiceCenter center = snapshot.getValue(ServiceCenter.class);
                    if (center != null) {
                        etCenterName.setText(center.getName());
                        etLocation.setText(center.getLocation());
                        etDescription.setText(center.getDescription());
                        etAddress.setText(center.getAddress());
                        etPhone.setText(center.getPhone());
                        etEmail.setText(center.getEmail());
                        cbActive.setChecked(center.isActive());
                    }
                })
                .addOnFailureListener(e -> 
                    Toast.makeText(this, getString(R.string.error_loading_data), Toast.LENGTH_SHORT).show());
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveCenter());

        btnAddService.setOnClickListener(v -> {
            if (centerId != null) {
                Intent intent = new Intent(this, AddEditServiceActivity.class);
                intent.putExtra(Constants.EXTRA_CENTER_ID, centerId);
                startActivity(intent);
            } else {
                Toast.makeText(this, R.string.save_center_first, Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void saveCenter() {
        String name = etCenterName.getText() != null ? etCenterName.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String address = etAddress.getText() != null ? etAddress.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        boolean active = cbActive.isChecked();

        // Validation
        boolean hasError = false;

        if (TextUtils.isEmpty(name)) {
            tilCenterName.setError(getString(R.string.required_field));
            hasError = true;
        } else {
            tilCenterName.setError(null);
        }

        if (TextUtils.isEmpty(location)) {
            tilLocation.setError(getString(R.string.required_field));
            hasError = true;
        } else {
            tilLocation.setError(null);
        }

        if (hasError) return;

        btnSave.setEnabled(false);

        if (centerId == null) {
            centerId = firebaseHelper.getServiceCentersRef().push().getKey();
        }

        ServiceCenter center = new ServiceCenter();
        center.setId(centerId);
        center.setName(name);
        center.setLocation(location);
        center.setDescription(description);
        center.setAddress(address);
        center.setPhone(phone);
        center.setEmail(email);
        center.setActive(active);
        center.setAdminId(firebaseHelper.getCurrentUserId());

        firebaseHelper.getServiceCentersRef().child(centerId).setValue(center)
                .addOnSuccessListener(aVoid -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, R.string.center_saved, Toast.LENGTH_SHORT).show();
                    isEditMode = true;
                    btnAddService.setEnabled(true);
                    btnDelete.setVisibility(android.view.View.VISIBLE);
                    setTitle(R.string.edit_center);
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, getString(R.string.error_saving) + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmation() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_center)
                .setMessage(R.string.delete_center_confirmation)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteCenter())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteCenter() {
        if (centerId == null) return;

        firebaseHelper.getServiceCentersRef().child(centerId).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, R.string.center_deleted, Toast.LENGTH_SHORT).show();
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
