package com.example.showcase;

public class TrafficFlowModel {
    public int localPort;
    public String remoteIp;
    public int remotePort;
    public String protocol;
    public String state;
    public String serviceName;

    public TrafficFlowModel(int localPort, String remoteIp, int remotePort, String protocol, String state, String serviceName) {
        this.localPort = localPort;
        this.remoteIp = remoteIp;
        this.remotePort = remotePort;
        this.protocol = protocol;
        this.state = state;
        this.serviceName = serviceName;
    }
}