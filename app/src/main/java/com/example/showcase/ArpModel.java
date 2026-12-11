package com.example.showcase;

public class ArpModel {
    public String ipAddress;
    public String macAddress;
    public String iface;
    public String hwType;
    public boolean isGateway;
    public boolean isSuspicious;
    public String warningMsg;

    public ArpModel(String ipAddress, String macAddress, String iface, String hwType, boolean isGateway, boolean isSuspicious, String warningMsg) {
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
        this.iface = iface;
        this.hwType = hwType;
        this.isGateway = isGateway;
        this.isSuspicious = isSuspicious;
        this.warningMsg = warningMsg;
    }
}