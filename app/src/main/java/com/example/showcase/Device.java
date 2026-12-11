package com.example.showcase;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class Device {
    public String ipAddress;
    public String hostname;
    public String status;
    public String macAddress;
    public String vendorName;
    public long latencyMs;
    public List<PortInfo> openPortInfos;

    public Device(String ipAddress) {
        this.ipAddress = ipAddress;
        this.hostname = "Scanning...";
        this.status = "Online";
        this.macAddress = "N/A";
        this.vendorName = "Unknown Vendor";
        this.latencyMs = -1;
        this.openPortInfos = new ArrayList<>();
    }

    @NonNull
    @Override
    public String toString() {
        return "Device{" +
                "ipAddress='" + ipAddress + '\'' +
                ", hostname='" + hostname + '\'' +
                ", status='" + status + '\'' +
                ", macAddress='" + macAddress + '\'' +
                ", latencyMs=" + latencyMs +
                ", openPortInfos=" + openPortInfos.size() +
                '}';
    }
}