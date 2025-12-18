package com.queueless.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.queueless.app.R;
import com.queueless.app.model.ServiceCenter;

import java.util.List;

public class ServiceCenterAdapter extends RecyclerView.Adapter<ServiceCenterAdapter.ViewHolder> {

    private List<ServiceCenter> centerList;
    private OnItemClickListener listener;
    private OnServiceCenterClickListener centerClickListener;

    public interface OnItemClickListener {
        void onItemClick(ServiceCenter center);
    }

    // Alternative interface for admin usage
    public interface OnServiceCenterClickListener {
        void onCenterClick(ServiceCenter center);
    }

    public ServiceCenterAdapter(List<ServiceCenter> centerList, OnItemClickListener listener) {
        this.centerList = centerList;
        this.listener = listener;
    }

    public ServiceCenterAdapter(List<ServiceCenter> centerList, OnServiceCenterClickListener listener) {
        this.centerList = centerList;
        this.centerClickListener = listener;
    }

    public void updateList(List<ServiceCenter> newList) {
        this.centerList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_center, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceCenter center = centerList.get(position);
        holder.bind(center, listener, centerClickListener);
    }

    @Override
    public int getItemCount() {
        return centerList != null ? centerList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvLocation;
        private final Chip chipStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCenterName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            chipStatus = itemView.findViewById(R.id.chipStatus);
        }

        void bind(ServiceCenter center, OnItemClickListener listener, OnServiceCenterClickListener centerListener) {
            tvName.setText(center.getName());
            tvLocation.setText(center.getLocation());

            if (center.isActive()) {
                chipStatus.setText(R.string.active);
                chipStatus.setChipBackgroundColorResource(R.color.serving_green_bg);
                chipStatus.setTextColor(itemView.getContext().getColor(R.color.serving_green));
            } else {
                chipStatus.setText(R.string.inactive);
                chipStatus.setChipBackgroundColorResource(R.color.cancelled_red_bg);
                chipStatus.setTextColor(itemView.getContext().getColor(R.color.cancelled_red));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(center);
                }
                if (centerListener != null) {
                    centerListener.onCenterClick(center);
                }
            });
        }
    }
}
