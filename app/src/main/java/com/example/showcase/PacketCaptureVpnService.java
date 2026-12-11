package com.example.showcase;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class PacketCaptureVpnService extends VpnService implements Runnable {

    public interface PacketListener {
        void onPacketCaptured(PacketModel packet);
    }

    private static final List<PacketListener> listeners = new ArrayList<>();
    private Thread vpnThread;
    private ParcelFileDescriptor vpnInterface = null;

    public static void addListener(PacketListener listener) {
        if (!listeners.contains(listener)) listeners.add(listener);
    }

    public static void removeListener(PacketListener listener) {
        listeners.remove(listener);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "STOP".equals(intent.getAction())) {
            stopVpn();
            return START_NOT_STICKY;
        }

        if (vpnThread == null || !vpnThread.isAlive()) {
            vpnThread = new Thread(this, "PacketCaptureVpnThread");
            vpnThread.start();
        }
        return START_STICKY;
    }

    @Override
    public void run() {
        try {
            Builder builder = new Builder();
            builder.addAddress("10.0.0.2", 24);
            builder.addRoute("0.0.0.0", 0);
            builder.setSession("SecurityAppPacketMonitor");

            vpnInterface = builder.establish();
            if (vpnInterface == null) return;

            FileInputStream in = new FileInputStream(vpnInterface.getFileDescriptor());
            FileOutputStream out = new FileOutputStream(vpnInterface.getFileDescriptor());

            byte[] buffer = new byte[32767];
            while (!Thread.currentThread().isInterrupted()) {
                int read = in.read(buffer);
                if (read > 0) {
                    out.write(buffer, 0, read);
                }
            }
        } catch (Exception ignored) {
        } finally {
            stopVpn();
        }
    }

    private void stopVpn() {
        try {
            if (vpnInterface != null) {
                vpnInterface.close();
                vpnInterface = null;
            }
        } catch (Exception ignored) {}

        if (vpnThread != null && vpnThread.isAlive()) {
            vpnThread.interrupt();
        }
        stopSelf();
    }

    @Override
    public void onDestroy() {
        stopVpn();
        super.onDestroy();
    }
}