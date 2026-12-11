package com.example.showcase;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ArpAdapter extends RecyclerView.Adapter<ArpAdapter.ArpViewHolder> {

    private final List<ArpModel> arpList;

    public ArpAdapter(List<ArpModel> arpList) {
        this.arpList = arpList;
    }

    @NonNull
    @Override
    public ArpViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_arp_entry, parent, false);
        return new ArpViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArpViewHolder holder, int position) {
        ArpModel item = arpList.get(position);
        holder.tvIp.setText(item.ipAddress + (item.isGateway ? " (Gateway Router)" : ""));
        holder.tvMac.setText("MAC: " + item.macAddress);
        holder.tvIface.setText("Interface: " + item.iface + " | HW: " + item.hwType);

        int badgeColor = Color.parseColor("#2E7D32");
        String badgeText = "NORMAL";

        if (item.isGateway) {
            badgeColor = Color.parseColor("#00B4D8");
            badgeText = "GATEWAY";
        }

        if (item.isSuspicious) {
            badgeColor = Color.parseColor("#C62828");
            badgeText = "ALERT: SPOOFED";
            holder.ivIcon.setColorFilter(Color.parseColor("#C62828"));
        } else {
            holder.ivIcon.setColorFilter(Color.parseColor("#1B263B"));
        }

        holder.tvBadge.setText(badgeText);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(8f);
        shape.setColor(badgeColor);
        holder.tvBadge.setBackground(shape);
    }

    @Override
    public int getItemCount() {
        return arpList.size();
    }

    static class ArpViewHolder extends RecyclerView.ViewHolder {
        TextView tvIp, tvMac, tvIface, tvBadge;
        ImageView ivIcon;

        public ArpViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIp = itemView.findViewById(R.id.tv_arp_ip);
            tvMac = itemView.findViewById(R.id.tv_arp_mac);
            tvIface = itemView.findViewById(R.id.tv_arp_iface);
            tvBadge = itemView.findViewById(R.id.tv_arp_status_badge);
            ivIcon = itemView.findViewById(R.id.iv_arp_icon);
        }
    }
}