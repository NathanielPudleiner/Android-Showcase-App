package com.example.showcase;

public class PortInfo {
    public int port;
    public String serviceName;
    public boolean isOpen;

    public PortInfo(int port, String serviceName, boolean isOpen) {
        this.port = port;
        this.serviceName = serviceName;
        this.isOpen = isOpen;
    }
}