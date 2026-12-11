package com.example.showcase;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class PacketAdapter extends RecyclerView.Adapter<PacketAdapter.PacketViewHolder> {

    public interface OnPacketClickListener {
        void onPacketClick(PacketModel packet);
    }

    private final List<PacketModel> packetList;
    private final OnPacketClickListener clickListener;

    public PacketAdapter(List<PacketModel> packetList, OnPacketClickListener clickListener) {
        this.packetList = packetList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public PacketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_packet, parent, false);
        return new PacketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PacketViewHolder holder, int position) {
        PacketModel pkt = packetList.get(position);
        holder.tvId.setText("#" + pkt.id);
        holder.tvTime.setText(pkt.timeStr);
        holder.tvProtocol.setText(pkt.protocol);
        
        String srcDstStr;
        if (pkt.sourcePort > 0 || pkt.destPort > 0) {
            srcDstStr = String.format(Locale.US, "%s:%d -> %s:%d", pkt.sourceIp, pkt.sourcePort, pkt.destIp, pkt.destPort);
        } else {
            srcDstStr = String.format(Locale.US, "%s -> %s", pkt.sourceIp, pkt.destIp);
        }
        holder.tvSrcDst.setText(srcDstStr);
        holder.tvLen.setText(pkt.packetSize + " B");
        holder.tvInfo.setText(pkt.info);

        int bgBgColor = Color.parseColor("#455A64");
        if ("DNS".equalsIgnoreCase(pkt.protocol)) bgBgColor = Color.parseColor("#2E7D32");
        else if ("HTTP".equalsIgnoreCase(pkt.protocol) || "HTTPS".equalsIgnoreCase(pkt.protocol)) bgBgColor = Color.parseColor("#7B1FA2");
        else if ("TCP".equalsIgnoreCase(pkt.protocol)) bgBgColor = Color.parseColor("#1565C0");
        else if ("UDP".equalsIgnoreCase(pkt.protocol)) bgBgColor = Color.parseColor("#EF6C00");
        else if ("ICMP".equalsIgnoreCase(pkt.protocol)) bgBgColor = Color.parseColor("#C62828");

        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(8f);
        shape.setColor(bgBgColor);
        holder.tvProtocol.setBackground(shape);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onPacketClick(pkt);
            }
        });
    }

    @Override
    public int getItemCount() {
        return packetList.size();
    }

    static class PacketViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvTime, tvProtocol, tvSrcDst, tvLen, tvInfo;

        public PacketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_pkt_id);
            tvTime = itemView.findViewById(R.id.tv_pkt_time);
            tvProtocol = itemView.findViewById(R.id.tv_pkt_protocol);
            tvSrcDst = itemView.findViewById(R.id.tv_pkt_src_dst);
            tvLen = itemView.findViewById(R.id.tv_pkt_len);
            tvInfo = itemView.findViewById(R.id.tv_pkt_info);
        }
    }
}