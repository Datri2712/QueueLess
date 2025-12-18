package com.queueless.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.queueless.app.R;
import com.queueless.app.model.UserToken;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.DateTimeUtils;

import java.util.List;

public class TokenAdapter extends RecyclerView.Adapter<TokenAdapter.ViewHolder> {

    private List<UserToken> tokenList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(UserToken token);
    }

    public TokenAdapter(List<UserToken> tokenList, OnItemClickListener listener) {
        this.tokenList = tokenList;
        this.listener = listener;
    }

    public void updateList(List<UserToken> newList) {
        this.tokenList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_token, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserToken token = tokenList.get(position);
        holder.bind(token, listener);
    }

    @Override
    public int getItemCount() {
        return tokenList != null ? tokenList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTokenNumber;
        private final TextView tvServiceName;
        private final TextView tvCenterName;
        private final TextView tvTimestamp;
        private final Chip chipStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTokenNumber = itemView.findViewById(R.id.tvTokenNumber);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvCenterName = itemView.findViewById(R.id.tvCenterName);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            chipStatus = itemView.findViewById(R.id.chipStatus);
        }

        void bind(UserToken token, OnItemClickListener listener) {
            // Token number is now a String
            String tokenNum = token.getTokenNumber();
            if (tokenNum != null && !tokenNum.startsWith("#") && !tokenNum.contains("-")) {
                tvTokenNumber.setText("#" + tokenNum);
            } else if (tokenNum != null) {
                tvTokenNumber.setText(tokenNum);
            } else {
                tvTokenNumber.setText("-");
            }
            
            tvServiceName.setText(token.getServiceName());
            tvCenterName.setText(token.getCenterName());
            tvTimestamp.setText(DateTimeUtils.getRelativeTime(token.getTimestamp()));
            
            String status = token.getStatus();
            if (status != null && !status.isEmpty()) {
                chipStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1));

                switch (status.toLowerCase()) {
                    case "waiting":
                        chipStatus.setChipBackgroundColorResource(R.color.waiting_yellow_bg);
                        chipStatus.setTextColor(itemView.getContext().getColor(R.color.waiting_yellow));
                        break;
                    case "serving":
                    case "called":
                        chipStatus.setChipBackgroundColorResource(R.color.serving_green_bg);
                        chipStatus.setTextColor(itemView.getContext().getColor(R.color.serving_green));
                        break;
                    case "cancelled":
                        chipStatus.setChipBackgroundColorResource(R.color.cancelled_red_bg);
                        chipStatus.setTextColor(itemView.getContext().getColor(R.color.cancelled_red));
                        break;
                    case "served":
                    case "completed":
                        chipStatus.setChipBackgroundColorResource(R.color.queue_blue_bg);
                        chipStatus.setTextColor(itemView.getContext().getColor(R.color.queue_blue));
                        break;
                    default:
                        chipStatus.setChipBackgroundColorResource(R.color.light_gray);
                        chipStatus.setTextColor(itemView.getContext().getColor(R.color.text_secondary));
                        break;
                }
            } else {
                chipStatus.setText("Unknown");
                chipStatus.setChipBackgroundColorResource(R.color.light_gray);
                chipStatus.setTextColor(itemView.getContext().getColor(R.color.text_secondary));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(token);
                }
            });
        }
    }
}
