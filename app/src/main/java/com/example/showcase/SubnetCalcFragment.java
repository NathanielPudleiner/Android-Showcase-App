package com.example.showcase;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class SubnetCalcFragment extends Fragment {

    private EditText etIp, etCidr;
    private TextView tvMask, tvWildcard, tvNetIp, tvBcastIp, tvFirstHost, tvLastHost, tvUsableHosts, tvClassType, tvBinaryIp, tvBinaryMask;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subnet_calc, container, false);

        etIp = view.findViewById(R.id.et_calc_ip);
        etCidr = view.findViewById(R.id.et_calc_cidr);
        MaterialButton btnCalculate = view.findViewById(R.id.btn_calculate_subnet);

        tvMask = view.findViewById(R.id.tv_res_mask);
        tvWildcard = view.findViewById(R.id.tv_res_wildcard);
        tvNetIp = view.findViewById(R.id.tv_res_net_ip);
        tvBcastIp = view.findViewById(R.id.tv_res_bcast_ip);
        tvFirstHost = view.findViewById(R.id.tv_res_first_host);
        tvLastHost = view.findViewById(R.id.tv_res_last_host);
        tvUsableHosts = view.findViewById(R.id.tv_res_usable_hosts);
        tvClassType = view.findViewById(R.id.tv_res_class_type);
        tvBinaryIp = view.findViewById(R.id.tv_res_binary_ip);
        tvBinaryMask = view.findViewById(R.id.tv_res_binary_mask);

        view.findViewById(R.id.btn_cidr_8).setOnClickListener(v -> etCidr.setText("8"));
        view.findViewById(R.id.btn_cidr_16).setOnClickListener(v -> etCidr.setText("16"));
        view.findViewById(R.id.btn_cidr_24).setOnClickListener(v -> etCidr.setText("24"));
        view.findViewById(R.id.btn_cidr_28).setOnClickListener(v -> etCidr.setText("28"));
        view.findViewById(R.id.btn_cidr_30).setOnClickListener(v -> etCidr.setText("30"));

        btnCalculate.setOnClickListener(v -> performCalculation());

        if (getContext() != null) {
            etIp.setText(NetUtils.getLocalIpAddress(getContext()));
        }

        performCalculation();

        return view;
    }

    private void performCalculation() {
        String ipStr = etIp.getText().toString().trim();
        String cidrStr = etCidr.getText().toString().trim();

        if (ipStr.isEmpty() || cidrStr.isEmpty()) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Please enter IP and CIDR mask", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        int cidr;
        try {
            cidr = Integer.parseInt(cidrStr);
            if (cidr < 0 || cidr > 32) return;
        } catch (Exception e) {
            return;
        }

        long ipLong;
        try {
            ipLong = NetUtils.ipToLong(ipStr);
        } catch (Exception e) {
            return;
        }

        long maskLong = (0xFFFFFFFFL << (32 - cidr)) & 0xFFFFFFFFL;
        long wildcardLong = ~maskLong & 0xFFFFFFFFL;

        long netLong = ipLong & maskLong;
        long bcastLong = netLong | wildcardLong;

        long firstHostLong = (cidr >= 31) ? netLong : netLong + 1;
        long lastHostLong = (cidr >= 31) ? bcastLong : bcastLong - 1;

        long totalHosts = (long) Math.pow(2, 32 - cidr);
        long usableHosts = (cidr >= 31) ? (cidr == 32 ? 1 : 2) : Math.max(0, totalHosts - 2);

        String maskStr = NetUtils.longToIp(maskLong);
        String wildcardStr = NetUtils.longToIp(wildcardLong);
        String netStr = NetUtils.longToIp(netLong);
        String bcastStr = NetUtils.longToIp(bcastLong);
        String firstHostStr = NetUtils.longToIp(firstHostLong);
        String lastHostStr = NetUtils.longToIp(lastHostLong);

        tvMask.setText(maskStr);
        tvWildcard.setText(wildcardStr);
        tvNetIp.setText(netStr);
        tvBcastIp.setText(bcastStr);
        tvFirstHost.setText(firstHostStr);
        tvLastHost.setText(lastHostStr);
        tvUsableHosts.setText(String.format(Locale.US, "%,d usable (%d total)", usableHosts, totalHosts));

        int firstOctet = (int) ((ipLong >> 24) & 0xFF);
        String ipClass = "Class C";
        if (firstOctet < 128) ipClass = "Class A";
        else if (firstOctet < 192) ipClass = "Class B";
        else if (firstOctet < 224) ipClass = "Class C";
        else if (firstOctet < 240) ipClass = "Class D (Multicast)";
        else ipClass = "Class E (Experimental)";

        boolean isPrivate = false;
        if (firstOctet == 10) isPrivate = true;
        else if (firstOctet == 172 && (((ipLong >> 16) & 0xFF) >= 16 && ((ipLong >> 16) & 0xFF) <= 31)) isPrivate = true;
        else if (firstOctet == 192 && ((ipLong >> 16) & 0xFF) == 168) isPrivate = true;

        tvClassType.setText(ipClass + (isPrivate ? " (Private)" : " (Public)"));

        tvBinaryIp.setText("IP:  " + toBinaryString(ipLong));
        tvBinaryMask.setText("MK:  " + toBinaryString(maskLong));
    }

    private String toBinaryString(long value) {
        StringBuilder sb = new StringBuilder();
        for (int i = 3; i >= 0; i--) {
            int octet = (int) ((value >> (i * 8)) & 0xFF);
            String bin = String.format(Locale.US, "%8s", Integer.toBinaryString(octet)).replace(' ', '0');
            sb.append(bin);
            if (i > 0) sb.append(".");
        }
        return sb.toString();
    }
}