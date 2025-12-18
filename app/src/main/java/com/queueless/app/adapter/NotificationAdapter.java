package com.queueless.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.queueless.app.R;
import com.queueless.app.model.Notification;
import com.queueless.app.utils.DateTimeUtils;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private final List<Notification> notificationList;
    private final OnNotificationClickListener listener;

    public interface OnNotificationClickListener {
        void onNotificationClick(Notification notification);
    }

    public NotificationAdapter(List<Notification> notificationList, OnNotificationClickListener listener) {
        this.notificationList = notificationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notification notification = notificationList.get(position);
        holder.bind(notification);
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardView;
        private final ImageView ivIcon;
        private final TextView tvTitle;
        private final TextView tvMessage;
        private final TextView tvTimestamp;
        private final View unreadIndicator;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            unreadIndicator = itemView.findViewById(R.id.unreadIndicator);
        }

        void bind(Notification notification) {
            tvTitle.setText(notification.getTitle());
            tvMessage.setText(notification.getMessage());
            tvTimestamp.setText(DateTimeUtils.getTimeAgo(notification.getTimestamp()));

            // Set icon based on notification type
            int iconRes = getIconForType(notification.getType());
            ivIcon.setImageResource(iconRes);

            // Show/hide unread indicator
            if (notification.isRead()) {
                unreadIndicator.setVisibility(View.GONE);
                cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), 
                        R.color.md_theme_light_surface));
            } else {
                unreadIndicator.setVisibility(View.VISIBLE);
                cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), 
                        R.color.notification_unread_bg));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNotificationClick(notification);
                }
            });
        }

        private int getIconForType(String type) {
            if (type == null) return R.drawable.ic_notifications;
            
            switch (type) {
                case "turn_approaching":
                    return R.drawable.ic_queue;
                case "your_turn":
                    return R.drawable.ic_check_circle;
                case "token_cancelled":
                    return R.drawable.ic_cancel;
                case "queue_update":
                    return R.drawable.ic_update;
                default:
                    return R.drawable.ic_notifications;
            }
        }
    }
}
