package com.example.showcase;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PingCheckerFragment extends Fragment {

    private EditText etTarget;
    private MaterialButton btnToggle;
    private TextView tvSentRecv, tvLoss, tvAvg, tvMin, tvMax, tvJitter, tvConsole;
    private ScrollView svConsole;

    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isPinging = false;
    private ExecutorService pingExecutor;

    private int sentCount = 0;
    private int recvCount = 0;
    private long minLatency = Long.MAX_VALUE;
    private long maxLatency = 0;
    private final List<Long> latencies = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ping_checker, container, false);

        etTarget = view.findViewById(R.id.et_ping_target);
        btnToggle = view.findViewById(R.id.btn_toggle_ping);
        tvSentRecv = view.findViewById(R.id.tv_ping_sent_recv);
        tvLoss = view.findViewById(R.id.tv_ping_loss);
        tvAvg = view.findViewById(R.id.tv_ping_avg);
        tvMin = view.findViewById(R.id.tv_ping_min);
        tvMax = view.findViewById(R.id.tv_ping_max);
        tvJitter = view.findViewById(R.id.tv_ping_jitter);
        tvConsole = view.findViewById(R.id.tv_ping_console);
        svConsole = view.findViewById(R.id.sv_console);

        btnToggle.setOnClickListener(v -> {
            if (isPinging) {
                stopPing();
            } else {
                startPing();
            }
        });

        return view;
    }

    private void startPing() {
        String target = etTarget.getText().toString().trim();
        if (target.isEmpty()) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Please enter target host or IP", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        isPinging = true;
        btnToggle.setText("Stop Ping");
        sentCount = 0;
        recvCount = 0;
        minLatency = Long.MAX_VALUE;
        maxLatency = 0;
        latencies.clear();

        tvConsole.setText("PING " + target + " (real-time stream):\n");

        pingExecutor = Executors.newSingleThreadExecutor();
        pingExecutor.execute(() -> {
            int seq = 1;
            while (isPinging) {
                sentCount++;
                long startTime = System.currentTimeMillis();
                boolean success = false;
                long rtt = -1;
                String logLine = "";

                try {
                    Process process = Runtime.getRuntime().exec("ping -c 1 -w 2 " + target);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.contains("bytes from") || line.contains("time=")) {
                            logLine = line;
                            success = true;
                            break;
                        }
                    }
                    process.waitFor();
                    rtt = System.currentTimeMillis() - startTime;
                } catch (Exception ignored) {}

                if (!success) {
                    try {
                        long start = System.currentTimeMillis();
                        InetAddress inet = InetAddress.getByName(target);
                        if (inet.isReachable(1000)) {
                            rtt = System.currentTimeMillis() - start;
                            success = true;
                            logLine = String.format(Locale.US, "64 bytes from %s: icmp_seq=%d time=%d ms", inet.getHostAddress(), seq, rtt);
                        }
                    } catch (Exception ignored) {}
                }

                if (success) {
                    recvCount++;
                    latencies.add(rtt);
                    if (rtt < minLatency) minLatency = rtt;
                    if (rtt > maxLatency) maxLatency = rtt;
                    if (logLine.isEmpty()) {
                        logLine = String.format(Locale.US, "64 bytes from %s: icmp_seq=%d time=%d ms", target, seq, rtt);
                    }
                } else {
                    logLine = String.format(Locale.US, "Request timeout for icmp_seq %d", seq);
                }

                final String finalLogLine = logLine;
                mainHandler.post(() -> {
                    if (isAdded()) {
                        updateUiStats();
                        tvConsole.append(finalLogLine + "\n");
                        svConsole.post(() -> svConsole.fullScroll(ScrollView.FOCUS_DOWN));
                    }
                });

                seq++;
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
    }

    private void updateUiStats() {
        tvSentRecv.setText(String.format(Locale.US, "%d / %d", sentCount, recvCount));

        int lossPct = (sentCount > 0) ? ((sentCount - recvCount) * 100 / sentCount) : 0;
        tvLoss.setText(String.format(Locale.US, "%d%%", lossPct));

        if (recvCount > 0) {
            long total = 0;
            for (long l : latencies) total += l;
            long avg = total / latencies.size();

            long totalVar = 0;
            for (long l : latencies) totalVar += Math.abs(l - avg);
            long jitter = totalVar / latencies.size();

            tvAvg.setText(String.format(Locale.US, "%d ms", avg));
            tvMin.setText(String.format(Locale.US, "%d ms", minLatency));
            tvMax.setText(String.format(Locale.US, "%d ms", maxLatency));
            tvJitter.setText(String.format(Locale.US, "%d ms", jitter));
        } else {
            tvAvg.setText("-- ms");
            tvMin.setText("-- ms");
            tvMax.setText("-- ms");
            tvJitter.setText("-- ms");
        }
    }

    private void stopPing() {
        isPinging = false;
        btnToggle.setText("Start Ping");
        if (pingExecutor != null && !pingExecutor.isShutdown()) {
            pingExecutor.shutdownNow();
        }
    }

    @Override
    public void onDestroyView() {
        stopPing();
        super.onDestroyView();
    }
}