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

public class TrafficFlowAdapter extends RecyclerView.Adapter<TrafficFlowAdapter.FlowViewHolder> {

    private final List<TrafficFlowModel> flowList;

    public TrafficFlowAdapter(List<TrafficFlowModel> flowList) {
        this.flowList = flowList;
    }

    @NonNull
    @Override
    public FlowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_traffic_flow, parent, false);
        return new FlowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FlowViewHolder holder, int position) {
        TrafficFlowModel item = flowList.get(position);
        holder.tvProto.setText(item.protocol);

        String remoteStr = String.format(Locale.US, "%s:%d (%s)", item.remoteIp, item.remotePort, item.serviceName);
        holder.tvRemote.setText(remoteStr);
        holder.tvState.setText(item.state);

        int bgBgColor = Color.parseColor("#1565C0");
        if ("UDP".equalsIgnoreCase(item.protocol)) bgBgColor = Color.parseColor("#EF6C00");
        else if ("DNS".equalsIgnoreCase(item.protocol)) bgBgColor = Color.parseColor("#2E7D32");

        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(8f);
        shape.setColor(bgBgColor);
        holder.tvProto.setBackground(shape);
    }

    @Override
    public int getItemCount() {
        return flowList.size();
    }

    static class FlowViewHolder extends RecyclerView.ViewHolder {
        TextView tvProto, tvRemote, tvState;

        public FlowViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProto = itemView.findViewById(R.id.tv_flow_proto);
            tvRemote = itemView.findViewById(R.id.tv_flow_remote);
            tvState = itemView.findViewById(R.id.tv_flow_state);
        }
    }
}