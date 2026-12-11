package com.example.showcase;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class LanScannerAdapter extends RecyclerView.Adapter<LanScannerAdapter.DeviceViewHolder> {

    public interface OnPortScanClickListener {
        void onPortScanClick(Device device);
    }

    private final List<Device> deviceList;
    private final OnPortScanClickListener portScanClickListener;

    public LanScannerAdapter(List<Device> deviceList, OnPortScanClickListener listener) {
        this.deviceList = deviceList;
        this.portScanClickListener = listener;
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_device, parent, false);
        return new DeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        Device device = deviceList.get(position);

        String name = (device.hostname != null && !device.hostname.isEmpty() && !device.hostname.equals(device.ipAddress)) 
                ? device.hostname 
                : "Network Device (" + device.ipAddress + ")";
        
        holder.tvHostname.setText(name);
        holder.tvIp.setText("IP Address: " + device.ipAddress);

        if (device.latencyMs >= 0) {
            holder.tvLatency.setText(String.format(Locale.US, "%d ms", device.latencyMs));
        } else {
            holder.tvLatency.setText("N/A");
        }

        holder.tvMac.setText("MAC: " + (device.macAddress != null ? device.macAddress : "N/A"));

        if (device.openPortInfos.isEmpty()) {
            holder.tvPortsSummary.setText("Open Ports: None scanned");
        } else {
            StringBuilder sb = new StringBuilder("Open Ports: ");
            for (int i = 0; i < device.openPortInfos.size(); i++) {
                PortInfo pi = device.openPortInfos.get(i);
                sb.append(pi.port).append(" (").append(pi.serviceName).append(")");
                if (i < device.openPortInfos.size() - 1) sb.append(", ");
            }
            holder.tvPortsSummary.setText(sb.toString());
        }

        holder.btnScanPorts.setOnClickListener(v -> {
            if (portScanClickListener != null) {
                portScanClickListener.onPortScanClick(device);
            }
        });
    }

    @Override
    public int getItemCount() {
        return deviceList.size();
    }

    static class DeviceViewHolder extends RecyclerView.ViewHolder {
        TextView tvIp, tvHostname, tvLatency, tvMac, tvPortsSummary;
        Button btnScanPorts;

        public DeviceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIp = itemView.findViewById(R.id.tv_device_ip);
            tvHostname = itemView.findViewById(R.id.tv_device_hostname);
            tvLatency = itemView.findViewById(R.id.tv_device_latency);
            tvMac = itemView.findViewById(R.id.tv_device_mac);
            tvPortsSummary = itemView.findViewById(R.id.tv_device_ports_summary);
            btnScanPorts = itemView.findViewById(R.id.btn_scan_ports);
        }
    }
}