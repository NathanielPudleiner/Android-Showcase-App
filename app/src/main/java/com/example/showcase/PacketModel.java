package com.example.showcase;

public class PacketModel {
    public long id;
    public String timeStr;
    public String protocol;
    public String sourceIp;
    public int sourcePort;
    public String destIp;
    public int destPort;
    public int packetSize;
    public String info;
    public String payloadHex;

    public PacketModel(long id, String timeStr, String protocol, String sourceIp, int sourcePort, String destIp, int destPort, int packetSize, String info, String payloadHex) {
        this.id = id;
        this.timeStr = timeStr;
        this.protocol = protocol;
        this.sourceIp = sourceIp;
        this.sourcePort = sourcePort;
        this.destIp = destIp;
        this.destPort = destPort;
        this.packetSize = packetSize;
        this.info = info;
        this.payloadHex = payloadHex;
    }
}