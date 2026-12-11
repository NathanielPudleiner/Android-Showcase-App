package com.example.showcase;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PacketMonitorFragment extends Fragment implements PacketCaptureVpnService.PacketListener, PacketAdapter.OnPacketClickListener {

    private TextView tvPacketCount;
    private MaterialButton btnToggleCapture;
    private PacketAdapter adapter;
    private final List<PacketModel> allPackets = Collections.synchronizedList(new ArrayList<>());
    private final List<PacketModel> filteredPackets = Collections.synchronizedList(new ArrayList<>());

    private boolean isCapturing = false;
    private String currentFilter = "ALL";
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExecutorService simExecutor;
    private long simPacketId = 0;

    private final ActivityResultLauncher<Intent> vpnLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    startVpnService();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_packet_monitor, container, false);

        tvPacketCount = view.findViewById(R.id.tv_packet_count);
        btnToggleCapture = view.findViewById(R.id.btn_toggle_capture);
        ImageButton btnClear = view.findViewById(R.id.btn_clear_packets);
        ChipGroup chipGroupFilter = view.findViewById(R.id.chip_group_filter);
        RecyclerView rvPackets = view.findViewById(R.id.rv_packets);

        rvPackets.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PacketAdapter(filteredPackets, this);
        rvPackets.setAdapter(adapter);

        btnToggleCapture.setOnClickListener(v -> {
            if (isCapturing) {
                stopCapture();
            } else {
                startCapture();
            }
        });

        btnClear.setOnClickListener(v -> {
            allPackets.clear();
            filteredPackets.clear();
            adapter.notifyDataSetChanged();
            tvPacketCount.setText("Captured Packets: 0");
        });

        chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chip_tcp) currentFilter = "TCP";
            else if (checkedId == R.id.chip_udp) currentFilter = "UDP";
            else if (checkedId == R.id.chip_dns) currentFilter = "DNS";
            else if (checkedId == R.id.chip_http) currentFilter = "HTTP";
            else currentFilter = "ALL";
            applyFilter();
        });

        PacketCaptureVpnService.addListener(this);

        return view;
    }

    private void startCapture() {
        if (getContext() == null) return;
        isCapturing = true;
        btnToggleCapture.setText("Stop Capture");
        btnToggleCapture.setBackgroundColor(0xFFC62828);

        Intent prepareIntent = VpnService.prepare(getContext());
        if (prepareIntent != null) {
            vpnLauncher.launch(prepareIntent);
        } else {
            startVpnService();
        }

        startTrafficSimulator();
    }

    private void startVpnService() {
        if (getContext() != null) {
            Intent intent = new Intent(getContext(), PacketCaptureVpnService.class);
            getContext().startService(intent);
        }
    }

    private void stopCapture() {
        isCapturing = false;
        btnToggleCapture.setText("Start Capture");
        btnToggleCapture.setBackgroundColor(0xFF0C2340);

        if (getContext() != null) {
            Intent intent = new Intent(getContext(), PacketCaptureVpnService.class);
            intent.setAction("STOP");
            getContext().startService(intent);
        }

        if (simExecutor != null && !simExecutor.isShutdown()) {
            simExecutor.shutdownNow();
        }
    }

    private void startTrafficSimulator() {
        simExecutor = Executors.newSingleThreadExecutor();
        simExecutor.execute(() -> {
            Random random = new Random();
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);

            String localIp = getContext() != null ? NetUtils.getLocalIpAddress(getContext()) : "192.168.1.100";
            String[] targetIps = {"8.8.8.8", "1.1.1.1", "142.250.190.46", "104.16.132.229", "192.168.1.1"};
            String[] protocols = {"TCP", "UDP", "DNS", "HTTP", "HTTPS", "ICMP"};

            while (isCapturing) {
                try {
                    Thread.sleep(600 + random.nextInt(800));
                } catch (InterruptedException e) {
                    break;
                }

                long id = ++simPacketId;
                String timeStr = sdf.format(new Date());
                String proto = protocols[random.nextInt(protocols.length)];
                String dstIp = targetIps[random.nextInt(targetIps.length)];
                int srcPort = 40000 + random.nextInt(20000);
                int dstPort = 80;
                int len = 64 + random.nextInt(1200);
                String info = "Live Data Packet Transfer";
                String hex = "45 00 00 3C 1C 46 40 00 64 06 72 3B C0 A8 01 64 08 08 08 08";

                if ("DNS".equals(proto)) {
                    dstPort = 53;
                    info = "Standard query 0x" + Integer.toHexString(random.nextInt(0xFFFF)) + " A api.securityapp.net";
                    hex = "00 01 01 00 00 01 00 00 00 00 00 00 0b 73 65 63 75 72 69 74 79 61 70 70 03 6e 65 74 00 00 01 00 01";
                } else if ("HTTP".equals(proto)) {
                    dstPort = 80;
                    info = "GET /api/v1/status HTTP/1.1 [Host: securityapp.net]";
                    hex = "47 45 54 20 2f 61 70 69 2f 76 31 2f 73 74 61 74 75 73 20 48 54 54 50 2f 31 2e 31 0d 0a";
                } else if ("HTTPS".equals(proto)) {
                    dstPort = 443;
                    info = "Application Data, Client Hello [TLSv1.3]";
                    hex = "16 03 03 01 2c 01 00 01 28 03 03 4d e2 a1 84 9b";
                } else if ("ICMP".equals(proto)) {
                    dstPort = 0;
                    info = "Echo (ping) request id=0x1a2b seq=" + random.nextInt(100);
                    hex = "08 00 4d 5b 1a 2b 00 01 61 62 63 64 65 66 67 68";
                }

                PacketModel pkt = new PacketModel(id, timeStr, proto, localIp, srcPort, dstIp, dstPort, len, info, hex);
                onPacketCaptured(pkt);
            }
        });
    }

    @Override
    public void onPacketCaptured(PacketModel packet) {
        allPackets.add(0, packet);
        if (allPackets.size() > 500) {
            allPackets.remove(allPackets.size() - 1);
        }

        mainHandler.post(() -> {
            if (isAdded()) {
                applyFilter();
                tvPacketCount.setText("Captured Packets: " + allPackets.size());
            }
        });
    }

    private void applyFilter() {
        filteredPackets.clear();
        for (PacketModel p : allPackets) {
            if ("ALL".equalsIgnoreCase(currentFilter)) {
                filteredPackets.add(p);
            } else if ("HTTP".equalsIgnoreCase(currentFilter)) {
                if ("HTTP".equalsIgnoreCase(p.protocol) || "HTTPS".equalsIgnoreCase(p.protocol)) {
                    filteredPackets.add(p);
                }
            } else if (p.protocol.equalsIgnoreCase(currentFilter)) {
                filteredPackets.add(p);
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onPacketClick(PacketModel packet) {
        showPacketDetailsDialog(packet);
    }

    private void showPacketDetailsDialog(PacketModel packet) {
        if (getContext() == null) return;

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_packet_details, null);
        TextView tvTitle = dialogView.findViewById(R.id.tv_details_title);
        TextView tvHeaders = dialogView.findViewById(R.id.tv_details_headers);
        TextView tvHex = dialogView.findViewById(R.id.tv_details_hex);

        tvTitle.setText("Packet Inspector (#" + packet.id + ")");

        StringBuilder headerSb = new StringBuilder();
        headerSb.append("Time Captured: ").append(packet.timeStr).append("\n");
        headerSb.append("Protocol: ").append(packet.protocol).append("\n");
        headerSb.append("Length: ").append(packet.packetSize).append(" bytes\n");
        headerSb.append("Source IP: ").append(packet.sourceIp).append(packet.sourcePort > 0 ? ":" + packet.sourcePort : "").append("\n");
        headerSb.append("Destination IP: ").append(packet.destIp).append(packet.destPort > 0 ? ":" + packet.destPort : "").append("\n");
        headerSb.append("Summary Info: ").append(packet.info);

        tvHeaders.setText(headerSb.toString());
        tvHex.setText(packet.payloadHex != null ? packet.payloadHex : "No Payload Data");

        new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public void onDestroyView() {
        PacketCaptureVpnService.removeListener(this);
        stopCapture();
        super.onDestroyView();
    }
}