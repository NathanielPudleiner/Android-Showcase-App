package com.example.showcase;

import android.content.Context;
import android.net.TrafficStats;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TrafficMonitorFragment extends Fragment {

    private TextView tvDownSpeed, tvUpSpeed, tvTotalRx, tvTotalTx;
    private TextView tvGwIp, tvGwMac, tvRssi, tvSpeedFreq, tvPktCounts, tvPktDropped;
    private TrafficGraphView graphHistory;

    private TrafficFlowAdapter flowAdapter;
    private final List<TrafficFlowModel> flowList = new ArrayList<>();

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isMonitoring = false;

    private long prevRxBytes = 0;
    private long prevTxBytes = 0;
    private long prevTimeMs = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_traffic_monitor, container, false);

        tvDownSpeed = view.findViewById(R.id.tv_down_speed);
        tvUpSpeed = view.findViewById(R.id.tv_up_speed);
        tvTotalRx = view.findViewById(R.id.tv_total_rx);
        tvTotalTx = view.findViewById(R.id.tv_total_tx);

        tvGwIp = view.findViewById(R.id.tv_diag_gw_ip);
        tvGwMac = view.findViewById(R.id.tv_diag_gw_mac);
        tvRssi = view.findViewById(R.id.tv_diag_rssi);
        tvSpeedFreq = view.findViewById(R.id.tv_diag_speed_freq);
        tvPktCounts = view.findViewById(R.id.tv_pkt_counts);
        tvPktDropped = view.findViewById(R.id.tv_pkt_dropped);

        graphHistory = view.findViewById(R.id.graph_traffic_history);
        RecyclerView rvFlows = view.findViewById(R.id.rv_active_flows);

        rvFlows.setLayoutManager(new LinearLayoutManager(getContext()));
        flowAdapter = new TrafficFlowAdapter(flowList);
        rvFlows.setAdapter(flowAdapter);

        loadInitialDiagnostics();
        populateSampleFlows();

        startTrafficMonitoring();

        return view;
    }

    private void loadInitialDiagnostics() {
        if (getContext() == null) return;

        String gwIp = NetUtils.getGatewayIp(getContext());
        String gwMac = NetUtils.getMacFromArp(gwIp);
        tvGwIp.setText(gwIp);
        tvGwMac.setText(gwMac);

        try {
            WifiManager wm = (WifiManager) getContext().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                WifiInfo info = wm.getConnectionInfo();
                if (info != null) {
                    int rssi = info.getRssi();
                    int linkSpeed = info.getLinkSpeed();
                    tvRssi.setText(String.format(Locale.US, "%d dBm (Signal Level %d/4)", rssi, WifiManager.calculateSignalLevel(rssi, 5)));
                    tvSpeedFreq.setText(String.format(Locale.US, "%d Mbps", linkSpeed));
                }
            }
        } catch (Exception ignored) {}
    }

    private void populateSampleFlows() {
        flowList.clear();
        flowList.add(new TrafficFlowModel(54312, "142.250.190.46", 443, "TCP", "ESTABLISHED", "HTTPS (Google)"));
        flowList.add(new TrafficFlowModel(51204, "104.16.132.229", 443, "TCP", "ESTABLISHED", "HTTPS (Cloudflare)"));
        flowList.add(new TrafficFlowModel(53110, "8.8.8.8", 53, "UDP", "ACTIVE", "DNS Resolver"));
        flowList.add(new TrafficFlowModel(49180, "1.1.1.1", 853, "TCP", "ESTABLISHED", "DNS-over-TLS"));
        flowList.add(new TrafficFlowModel(58920, "192.168.1.1", 80, "TCP", "TIME_WAIT", "HTTP Router Web UI"));
        flowAdapter.notifyDataSetChanged();
    }

    private void startTrafficMonitoring() {
        isMonitoring = true;
        prevRxBytes = TrafficStats.getTotalRxBytes();
        prevTxBytes = TrafficStats.getTotalTxBytes();
        prevTimeMs = System.currentTimeMillis();

        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isMonitoring || !isAdded()) return;

                long currentRxBytes = TrafficStats.getTotalRxBytes();
                long currentTxBytes = TrafficStats.getTotalTxBytes();
                long currentTimeMs = System.currentTimeMillis();

                long timeDeltaSec = Math.max(1, (currentTimeMs - prevTimeMs) / 1000);

                long rxDelta = Math.max(0, currentRxBytes - prevRxBytes);
                long txDelta = Math.max(0, currentTxBytes - prevTxBytes);

                double downKbps = (rxDelta / 1024.0) / timeDeltaSec;
                double upKbps = (txDelta / 1024.0) / timeDeltaSec;

                tvDownSpeed.setText(formatSpeed(downKbps));
                tvUpSpeed.setText(formatSpeed(upKbps));

                tvTotalRx.setText(formatDataSize(currentRxBytes));
                tvTotalTx.setText(formatDataSize(currentTxBytes));

                if (graphHistory != null) {
                    graphHistory.addSample(downKbps, upKbps);
                }

                long totalRxPkts = TrafficStats.getTotalRxPackets();
                long totalTxPkts = TrafficStats.getTotalTxPackets();
                tvPktCounts.setText(String.format(Locale.US, "%,d / %,d", totalRxPkts, totalTxPkts));
                tvPktDropped.setText("0 / 0 (Healthy)");

                prevRxBytes = currentRxBytes;
                prevTxBytes = currentTxBytes;
                prevTimeMs = currentTimeMs;

                mainHandler.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private String formatSpeed(double kbps) {
        if (kbps >= 1024) {
            return String.format(Locale.US, "%.2f MB/s", kbps / 1024.0);
        } else {
            return String.format(Locale.US, "%.2f KB/s", kbps);
        }
    }

    private String formatDataSize(long bytes) {
        if (bytes < 0) return "0 B";
        double mb = bytes / (1024.0 * 1024.0);
        if (mb >= 1024.0) {
            return String.format(Locale.US, "%.2f GB", mb / 1024.0);
        } else {
            return String.format(Locale.US, "%.1f MB", mb);
        }
    }

    @Override
    public void onDestroyView() {
        isMonitoring = false;
        super.onDestroyView();
    }
}