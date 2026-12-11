package com.example.showcase;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class LanScannerFragment extends Fragment implements LanScannerAdapter.OnPortScanClickListener {

    private EditText etSubnet;
    private MaterialButton btnScan;
    private ProgressBar pbScan;
    private TextView tvStatus;
    private LanScannerAdapter adapter;
    private final List<Device> deviceList = Collections.synchronizedList(new ArrayList<>());

    private ExecutorService scanExecutor;
    private boolean isScanning = false;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private ExecutorService portScanExecutor;
    private boolean isPortScanning = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lan_scanner, container, false);

        etSubnet = view.findViewById(R.id.et_subnet);
        btnScan = view.findViewById(R.id.btn_start_lan_scan);
        pbScan = view.findViewById(R.id.pb_lan_scan);
        tvStatus = view.findViewById(R.id.tv_scan_status);
        RecyclerView rvDevices = view.findViewById(R.id.rv_devices);

        rvDevices.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new LanScannerAdapter(deviceList, this);
        rvDevices.setAdapter(adapter);

        if (getContext() != null) {
            String localIp = NetUtils.getLocalIpAddress(getContext());
            String subnetPrefix = localIp.substring(0, localIp.lastIndexOf('.')) + ".0/24";
            etSubnet.setText(subnetPrefix);
        }

        btnScan.setOnClickListener(v -> {
            if (isScanning) {
                stopScan();
            } else {
                startSubnetScan();
            }
        });

        return view;
    }

    private void startSubnetScan() {
        String input = etSubnet.getText().toString().trim();
        if (input.isEmpty() || !input.contains(".")) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Invalid Subnet Range", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        String baseIp = input.contains("/") ? input.substring(0, input.indexOf('/')) : input;
        String prefix = baseIp.substring(0, baseIp.lastIndexOf('.'));

        deviceList.clear();
        adapter.notifyDataSetChanged();

        isScanning = true;
        btnScan.setText("Stop Scan");
        pbScan.setVisibility(View.VISIBLE);
        pbScan.setProgress(0);
        tvStatus.setText(String.format("Scanning subnet %s.1 to %s.254...", prefix, prefix));

        scanExecutor = Executors.newFixedThreadPool(25);
        AtomicInteger progressCounter = new AtomicInteger(0);

        for (int i = 1; i <= 254; i++) {
            final String targetIp = prefix + "." + i;
            scanExecutor.execute(() -> {
                if (!isScanning) return;
                try {
                    long startTime = System.currentTimeMillis();
                    InetAddress inet = InetAddress.getByName(targetIp);
                    boolean isReachable = inet.isReachable(600);

                    if (!isReachable) {
                        try (Socket socket = new Socket()) {
                            socket.connect(new InetSocketAddress(targetIp, 80), 300);
                            isReachable = true;
                        } catch (Exception ignored) {}
                    }

                    long duration = System.currentTimeMillis() - startTime;

                    if (isReachable) {
                        Device dev = new Device(targetIp);
                        dev.latencyMs = duration;
                        try {
                            String host = inet.getCanonicalHostName();
                            dev.hostname = host.equals(targetIp) ? "Device (" + targetIp + ")" : host;
                        } catch (Exception e) {
                            dev.hostname = "Host " + targetIp;
                        }

                        dev.macAddress = NetUtils.getMacFromArp(targetIp);

                        mainHandler.post(() -> {
                            deviceList.add(dev);
                            adapter.notifyDataSetChanged();
                            tvStatus.setText(String.format(Locale.US, "Found %d online device(s)...", deviceList.size()));
                        });
                    }
                } catch (Exception ignored) {
                } finally {
                    int current = progressCounter.incrementAndGet();
                    mainHandler.post(() -> {
                        if (isAdded()) {
                            pbScan.setProgress(current);
                            if (current >= 254) {
                                finishScan();
                            }
                        }
                    });
                }
            });
        }
    }

    private void stopScan() {
        isScanning = false;
        if (scanExecutor != null && !scanExecutor.isShutdown()) {
            scanExecutor.shutdownNow();
        }
        finishScan();
    }

    private void finishScan() {
        isScanning = false;
        btnScan.setText("Start Scan");
        pbScan.setVisibility(View.GONE);
        tvStatus.setText(String.format(Locale.US, "Scan Complete. Discovered %d active devices.", deviceList.size()));
    }

    @Override
    public void onPortScanClick(Device device) {
        showPortScanDialog(device);
    }

    private void showPortScanDialog(Device device) {
        if (getContext() == null) return;

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_port_scan, null);
        TextView tvTitle = dialogView.findViewById(R.id.tv_dialog_title);
        TextView tvSubtitle = dialogView.findViewById(R.id.tv_dialog_subtitle);
        Spinner spinnerMode = dialogView.findViewById(R.id.spinner_port_mode);
        LinearLayout llCustom = dialogView.findViewById(R.id.ll_custom_range);
        EditText etStart = dialogView.findViewById(R.id.et_port_start);
        EditText etEnd = dialogView.findViewById(R.id.et_port_end);
        MaterialButton btnAction = dialogView.findViewById(R.id.btn_dialog_action);
        ProgressBar pbPortScan = dialogView.findViewById(R.id.tv_dialog_pb);
        TextView tvDialogStatus = dialogView.findViewById(R.id.tv_dialog_status);
        TextView tvResults = dialogView.findViewById(R.id.tv_dialog_results);

        tvTitle.setText("Port & Service Scanner");
        tvSubtitle.setText("Target Device: " + device.ipAddress);

        String[] modes = {
                "Common Services (~100 Ports)",
                "Well-Known Ports (1 - 1024)",
                "Full Port Range (1 - 65535)",
                "Custom Port Range"
        };

        ArrayAdapter<String> adapterModes = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, modes);
        spinnerMode.setAdapter(adapterModes);

        spinnerMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 3) {
                    llCustom.setVisibility(View.VISIBLE);
                } else {
                    llCustom.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setNegativeButton("Close", (d, which) -> {
                    stopPortScan();
                    d.dismiss();
                })
                .create();

        dialog.setOnDismissListener(d -> stopPortScan());
        dialog.show();

        btnAction.setOnClickListener(v -> {
            if (isPortScanning) {
                stopPortScan();
                btnAction.setText("Start Service Scan");
                tvDialogStatus.setText("Scan cancelled.");
            } else {
                int modePos = spinnerMode.getSelectedItemPosition();
                List<Integer> portsToScan = new ArrayList<>();

                if (modePos == 0) {
                    portsToScan.addAll(NetUtils.PORT_SERVICES.keySet());
                } else if (modePos == 1) {
                    for (int p = 1; p <= 1024; p++) portsToScan.add(p);
                } else if (modePos == 2) {
                    for (int p = 1; p <= 65535; p++) portsToScan.add(p);
                } else {
                    int startPort = 1;
                    int endPort = 65535;
                    try {
                        startPort = Integer.parseInt(etStart.getText().toString().trim());
                        endPort = Integer.parseInt(etEnd.getText().toString().trim());
                    } catch (Exception ignored) {}
                    startPort = Math.max(1, Math.min(65535, startPort));
                    endPort = Math.max(startPort, Math.min(65535, endPort));

                    for (int p = startPort; p <= endPort; p++) portsToScan.add(p);
                }

                startPortSweep(device, portsToScan, btnAction, pbPortScan, tvDialogStatus, tvResults);
            }
        });
    }

    private void startPortSweep(Device device, List<Integer> portsToScan, MaterialButton btnAction, ProgressBar pbPortScan, TextView tvDialogStatus, TextView tvResults) {
        isPortScanning = true;
        btnAction.setText("Stop Scan");
        pbPortScan.setProgress(0);
        tvResults.setText("Initiating multi-threaded port scan across " + portsToScan.size() + " ports...\n");

        List<PortInfo> foundPorts = Collections.synchronizedList(new ArrayList<>());
        StringBuilder logSb = new StringBuilder();

        int totalPorts = portsToScan.size();
        AtomicInteger scannedCount = new AtomicInteger(0);

        portScanExecutor = Executors.newFixedThreadPool(80);

        for (int port : portsToScan) {
            portScanExecutor.execute(() -> {
                if (!isPortScanning) return;
                boolean open = false;

                try (Socket socket = new Socket()) {
                    socket.connect(new InetSocketAddress(device.ipAddress, port), 250);
                    open = true;
                } catch (Exception ignored) {}

                if (open) {
                    String serviceName = NetUtils.getServiceName(port);
                    PortInfo info = new PortInfo(port, serviceName, true);
                    foundPorts.add(info);

                    String line = String.format(Locale.US, "✔ Port %d [%s] is OPEN\n", port, serviceName);
                    mainHandler.post(() -> {
                        logSb.append(line);
                        tvResults.setText(logSb.toString());
                    });
                }

                int current = scannedCount.incrementAndGet();
                if (current % 10 == 0 || current == totalPorts) {
                    int percent = (current * 100) / totalPorts;
                    mainHandler.post(() -> {
                        pbPortScan.setProgress(percent);
                        tvDialogStatus.setText(String.format(Locale.US, "Progress: %d / %d (%d%%) | Open: %d", current, totalPorts, percent, foundPorts.size()));
                    });
                }

                if (current >= totalPorts) {
                    mainHandler.post(() -> {
                        isPortScanning = false;
                        btnAction.setText("Start Service Scan");
                        tvDialogStatus.setText(String.format(Locale.US, "Scan Complete. Discovered %d open ports.", foundPorts.size()));
                        device.openPortInfos.clear();
                        device.openPortInfos.addAll(foundPorts);
                        adapter.notifyDataSetChanged();
                    });
                }
            });
        }
    }

    private void stopPortScan() {
        isPortScanning = false;
        if (portScanExecutor != null && !portScanExecutor.isShutdown()) {
            portScanExecutor.shutdownNow();
        }
    }

    @Override
    public void onDestroyView() {
        stopScan();
        stopPortScan();
        super.onDestroyView();
    }
}