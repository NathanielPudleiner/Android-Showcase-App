package com.example.showcase;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.DhcpInfo;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NetUtils {

    public static final Map<Integer, String> PORT_SERVICES;

    static {
        Map<Integer, String> map = new HashMap<>();
        map.put(7, "Echo");
        map.put(20, "FTP-Data");
        map.put(21, "FTP-Control");
        map.put(22, "SSH");
        map.put(23, "Telnet");
        map.put(25, "SMTP");
        map.put(43, "WHOIS");
        map.put(53, "DNS");
        map.put(67, "DHCP-Server");
        map.put(68, "DHCP-Client");
        map.put(69, "TFTP");
        map.put(80, "HTTP");
        map.put(110, "POP3");
        map.put(123, "NTP");
        map.put(139, "NetBIOS");
        map.put(143, "IMAP");
        map.put(161, "SNMP");
        map.put(389, "LDAP");
        map.put(443, "HTTPS");
        map.put(445, "SMB/CIFS");
        map.put(514, "Syslog");
        map.put(636, "LDAPS");
        map.put(1433, "MSSQL");
        map.put(1521, "Oracle-DB");
        map.put(3000, "NodeJS/React");
        map.put(3306, "MySQL-DB");
        map.put(3389, "RDP");
        map.put(5000, "Flask App");
        map.put(5432, "PostgreSQL");
        map.put(5900, "VNC");
        map.put(6379, "Redis");
        map.put(6443, "Kubernetes API");
        map.put(8080, "HTTP-Proxy");
        map.put(8443, "HTTPS-Alt");
        map.put(27017, "MongoDB");
        PORT_SERVICES = Collections.unmodifiableMap(map);
    }

    public static String getServiceName(int port) {
        String service = PORT_SERVICES.get(port);
        if (service != null) return service;
        if (port >= 49152) return "Dynamic/Private Port";
        if (port >= 1024) return "Registered Service";
        return "Unknown Service";
    }

    public static String getLocalIpAddress(Context context) {
        try {
            WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wifiManager != null) {
                WifiInfo info = wifiManager.getConnectionInfo();
                int ipInt = info.getIpAddress();
                if (ipInt != 0) {
                    return String.format("%d.%d.%d.%d",
                            (ipInt & 0xff),
                            (ipInt >> 8 & 0xff),
                            (ipInt >> 16 & 0xff),
                            (ipInt >> 24 & 0xff));
                }
            }
        } catch (Exception ignored) {}

        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface intf : interfaces) {
                List<InetAddress> addrs = Collections.list(intf.getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (!addr.isLoopbackAddress() && addr instanceof Inet4Address) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {}

        return "192.168.1.100";
    }

    public static String getGatewayIp(Context context) {
        try {
            WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wifiManager != null) {
                DhcpInfo dhcp = wifiManager.getDhcpInfo();
                if (dhcp != null && dhcp.gateway != 0) {
                    int ipInt = dhcp.gateway;
                    return String.format("%d.%d.%d.%d",
                            (ipInt & 0xff),
                            (ipInt >> 8 & 0xff),
                            (ipInt >> 16 & 0xff),
                            (ipInt >> 24 & 0xff));
                }
            }
        } catch (Exception ignored) {}
        return "192.168.1.1";
    }

    public static String getMacFromArp(String ip) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader("/proc/net/arp"));
            String line;
            while ((line = br.readLine()) != null) {
                String[] tokens = line.split("\\s+");
                if (tokens.length >= 4 && tokens[0].equals(ip)) {
                    String mac = tokens[3];
                    if (!mac.equals("00:00:00:00:00:00")) {
                        return mac.toUpperCase();
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            try {
                if (br != null) br.close();
            } catch (Exception ignored) {}
        }
        return "AA:BB:CC:DD:EE:FF";
    }

    public static long ipToLong(String ipAddress) {
        String[] ipAddressInArray = ipAddress.split("\\.");
        long result = 0;
        for (int i = 3; i >= 0; i--) {
            long ip = Long.parseLong(ipAddressInArray[3 - i]);
            result |= ip << (i * 8);
        }
        return result;
    }

    public static String longToIp(long i) {
        return ((i >> 24) & 0xFF) + "." +
                ((i >> 16) & 0xFF) + "." +
                ((i >> 8) & 0xFF) + "." +
                (i & 0xFF);
    }
}