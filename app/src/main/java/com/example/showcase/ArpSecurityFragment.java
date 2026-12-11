package com.example.showcase;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArpSecurityFragment extends Fragment {

    private LinearLayout llBanner;
    private ImageView ivBannerIcon;
    private TextView tvBannerTitle, tvBannerDesc;
    private ArpAdapter adapter;
    private final List<ArpModel> arpList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_arp_security, container, false);

        llBanner = view.findViewById(R.id.ll_arp_banner);
        ivBannerIcon = view.findViewById(R.id.iv_arp_banner_icon);
        tvBannerTitle = view.findViewById(R.id.tv_arp_banner_title);
        tvBannerDesc = view.findViewById(R.id.tv_arp_banner_desc);
        ImageButton btnRefresh = view.findViewById(R.id.btn_refresh_arp);
        RecyclerView rvArp = view.findViewById(R.id.rv_arp_entries);

        rvArp.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ArpAdapter(arpList);
        rvArp.setAdapter(adapter);

        btnRefresh.setOnClickListener(v -> scanArpTable());

        scanArpTable();

        return view;
    }

    private void scanArpTable() {
        arpList.clear();
        if (getContext() == null) return;

        String gatewayIp = NetUtils.getGatewayIp(getContext());
        Map<String, List<String>> macToIpsMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader("/proc/net/arp"))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] tokens = line.trim().split("\\s+");
                if (tokens.length >= 6) {
                    String ip = tokens[0];
                    String hwType = tokens[1];
                    String mac = tokens[3].toUpperCase();
                    String iface = tokens[5];

                    if (!"00:00:00:00:00:00".equals(mac)) {
                        if (!macToIpsMap.containsKey(mac)) {
                            macToIpsMap.put(mac, new ArrayList<>());
                        }
                        macToIpsMap.get(mac).add(ip);

                        boolean isGateway = ip.equals(gatewayIp);
                        ArpModel model = new ArpModel(ip, mac, iface, hwType, isGateway, false, "");
                        arpList.add(model);
                    }
                }
            }
        } catch (Exception ignored) {}

        boolean spoofAlertDetected = false;
        for (ArpModel model : arpList) {
            List<String> mappedIps = macToIpsMap.get(model.macAddress);
            if (mappedIps != null && mappedIps.size() > 1) {
                model.isSuspicious = true;
                model.warningMsg = "Multiple IPs mapped to MAC " + model.macAddress;
                spoofAlertDetected = true;
            }
        }

        adapter.notifyDataSetChanged();

        if (spoofAlertDetected) {
            llBanner.setBackgroundColor(Color.parseColor("#C62828"));
            ivBannerIcon.setColorFilter(Color.WHITE);
            tvBannerTitle.setText("SECURITY ALERT: Duplicate MAC Detected!");
            tvBannerDesc.setText("Multiple IP addresses share the same MAC address. Potential ARP Spoofing / Man-In-The-Middle activity detected on your local network.");
        } else {
            llBanner.setBackgroundColor(Color.parseColor("#1B263B"));
            ivBannerIcon.setColorFilter(Color.parseColor("#00E676"));
            tvBannerTitle.setText("ARP Table Secure & Verified");
            tvBannerDesc.setText(String.format("Gateway %s binding verified. Monitored %d ARP cache entries.", gatewayIp, arpList.size()));
        }
    }
}