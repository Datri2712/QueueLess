package com.queueless.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.queueless.app.R;
import com.queueless.app.model.Service;

import java.util.List;

public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ViewHolder> {

    private List<Service> serviceList;
    private OnItemClickListener bookListener;
    private OnServiceClickListener selectListener;
    private boolean isSelectionMode = false;

    // Interface for booking services (user side)
    public interface OnItemClickListener {
        void onBookClick(Service service);
    }

    // Interface for selecting services (admin side - queue management)
    public interface OnServiceClickListener {
        void onServiceClick(Service service);
    }

    // Constructor for user booking mode
    public ServiceAdapter(List<Service> serviceList, OnItemClickListener listener) {
        this.serviceList = serviceList;
        this.bookListener = listener;
        this.isSelectionMode = false;
    }

    // Constructor for admin selection mode
    public ServiceAdapter(List<Service> serviceList, OnServiceClickListener listener) {
        this.serviceList = serviceList;
        this.selectListener = listener;
        this.isSelectionMode = true;
    }

    public void updateList(List<Service> newList) {
        this.serviceList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Service service = serviceList.get(position);
        if (isSelectionMode) {
            holder.bindSelectable(service, selectListener);
        } else {
            holder.bindBookable(service, bookListener);
        }
    }

    @Override
    public int getItemCount() {
        return serviceList != null ? serviceList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvAvgTime;
        private final Chip chipStatus;
        private final MaterialButton btnBook;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvServiceName);
            tvAvgTime = itemView.findViewById(R.id.tvAvgTime);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            btnBook = itemView.findViewById(R.id.btnBook);
        }

        void bindBookable(Service service, OnItemClickListener listener) {
            tvName.setText(service.getName());
            tvAvgTime.setText(service.getAvgTime() + " min");

            if (service.isActive()) {
                chipStatus.setText(R.string.active);
                chipStatus.setChipBackgroundColorResource(R.color.serving_green_bg);
                chipStatus.setTextColor(itemView.getContext().getColor(R.color.serving_green));
                btnBook.setEnabled(true);
            } else {
                chipStatus.setText(R.string.inactive);
                chipStatus.setChipBackgroundColorResource(R.color.cancelled_red_bg);
                chipStatus.setTextColor(itemView.getContext().getColor(R.color.cancelled_red));
                btnBook.setEnabled(false);
            }

            btnBook.setVisibility(View.VISIBLE);
            btnBook.setOnClickListener(v -> {
                if (listener != null && service.isActive()) {
                    listener.onBookClick(service);
                }
            });
        }

        void bindSelectable(Service service, OnServiceClickListener listener) {
            tvName.setText(service.getName());
            tvAvgTime.setText(service.getAvgTime() + " min");

            if (service.isActive()) {
                chipStatus.setText(R.string.active);
                chipStatus.setChipBackgroundColorResource(R.color.serving_green_bg);
                chipStatus.setTextColor(itemView.getContext().getColor(R.color.serving_green));
            } else {
                chipStatus.setText(R.string.inactive);
                chipStatus.setChipBackgroundColorResource(R.color.cancelled_red_bg);
                chipStatus.setTextColor(itemView.getContext().getColor(R.color.cancelled_red));
            }

            // Hide book button in selection mode - whole item is clickable
            btnBook.setVisibility(View.GONE);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onServiceClick(service);
                }
            });
        }
    }
}
