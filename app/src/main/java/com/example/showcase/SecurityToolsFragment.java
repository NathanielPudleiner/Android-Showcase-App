package com.example.showcase;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;

// SecurityToolsFragment - Hosts all 6 of Nathaniel Pudleiner's SecurityApp tools
public class SecurityToolsFragment extends Fragment {

    private TabLayout tabLayoutSecurity;

    public SecurityToolsFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_security_tools, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tabLayoutSecurity = view.findViewById(R.id.tabLayoutSecurity);

        tabLayoutSecurity.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switchTab(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Default to first tab (Subnet Calculator)
        switchTab(0);
    }

    private void switchTab(int position) {
        Fragment selectedFragment;
        switch (position) {
            case 0:
                selectedFragment = new SubnetCalcFragment();
                break;
            case 1:
                selectedFragment = new PingCheckerFragment();
                break;
            case 2:
                selectedFragment = new LanScannerFragment();
                break;
            case 3:
                selectedFragment = new ArpSecurityFragment();
                break;
            case 4:
                selectedFragment = new PacketMonitorFragment();
                break;
            case 5:
                selectedFragment = new TrafficMonitorFragment();
                break;
            default:
                selectedFragment = new SubnetCalcFragment();
                break;
        }

        getChildFragmentManager().beginTransaction()
                .replace(R.id.containerSecurityChild, selectedFragment)
                .commit();
    }
}