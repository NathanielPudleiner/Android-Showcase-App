package com.example.showcase;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

// JourneyIntentsFragment - Text-based military base escape game based on A Journey of Intents
public class JourneyIntentsFragment extends Fragment {

    private TextView tvAgentName;
    private TextView tvGadgetsCount;
    private TextView tvPassStatus;
    private TextView tvRoomTitle;
    private TextView tvRoomDescription;
    private EditText etAgentInput;
    private Button btnChoice1;
    private Button btnChoice2;
    private Button btnResetGame;

    // Game State Variables
    private int currentStage = 1;
    private String agentName = "007";
    private int gadgetsFound = 0;
    private boolean hasSecurityPass = false;

    public JourneyIntentsFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_journey_intents, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvAgentName = view.findViewById(R.id.tvAgentName);
        tvGadgetsCount = view.findViewById(R.id.tvGadgetsCount);
        tvPassStatus = view.findViewById(R.id.tvPassStatus);
        tvRoomTitle = view.findViewById(R.id.tvRoomTitle);
        tvRoomDescription = view.findViewById(R.id.tvRoomDescription);
        etAgentInput = view.findViewById(R.id.etAgentInput);
        btnChoice1 = view.findViewById(R.id.btnChoice1);
        btnChoice2 = view.findViewById(R.id.btnChoice2);
        btnResetGame = view.findViewById(R.id.btnResetGame);

        btnChoice1.setOnClickListener(v -> handleChoice1());
        btnChoice2.setOnClickListener(v -> handleChoice2());
        btnResetGame.setOnClickListener(v -> resetGame());

        updateUiState();
    }

    private void handleChoice1() {
        if (currentStage == 1) {
            String input = etAgentInput.getText().toString().trim();
            if (!input.isEmpty()) {
                agentName = input;
            }
            tvAgentName.setText(agentName);
            etAgentInput.setVisibility(View.GONE);
            currentStage = 2; // Guard Room
            Toast.makeText(getContext(), "Mission Started! Good luck Agent " + agentName, Toast.LENGTH_SHORT).show();
        } else if (currentStage == 2) {
            // Guard Room -> Sneak past guards to Barracks
            currentStage = 3;
        } else if (currentStage == 3) {
            // Barracks -> Move to Mess Hall & search for gadget
            gadgetsFound++;
            currentStage = 4;
        } else if (currentStage == 4) {
            // Mess Hall -> Proceed to Armory
            hasSecurityPass = true;
            currentStage = 5;
        } else if (currentStage == 5) {
            // Armory -> Proceed to Computer Room
            gadgetsFound++;
            currentStage = 6;
        } else if (currentStage == 6) {
            // Computer Room -> Proceed to Secret Tunnel
            currentStage = 7;
        } else if (currentStage == 7) {
            // Secret Tunnel -> Escape to Helipad & Victory!
            currentStage = 8;
        }
        updateUiState();
    }

    private void handleChoice2() {
        if (currentStage == 3) {
            // Alternate path: Search Barracks lockers for gadgets
            gadgetsFound++;
            Toast.makeText(getContext(), "You found a EMP Grenade gadget in a locker!", Toast.LENGTH_SHORT).show();
            currentStage = 4;
        } else if (currentStage == 5) {
            // Search Armory for security pass
            hasSecurityPass = true;
            Toast.makeText(getContext(), "You acquired Level 4 Security Clearance!", Toast.LENGTH_SHORT).show();
        }
        updateUiState();
    }

    private void updateUiState() {
        tvGadgetsCount.setText(String.valueOf(gadgetsFound));
        tvPassStatus.setText(hasSecurityPass ? "YES" : "NO");

        switch (currentStage) {
            case 1:
                tvRoomTitle.setText("📍 Stage 1: Holding Cell");
                tvRoomDescription.setText("You wake up trapped inside a secure holding cell in an enemy military facility. Enter your agent codename below and tap Start Mission to begin your escape!");
                btnChoice1.setText("Start Escape Mission");
                btnChoice2.setVisibility(View.GONE);
                btnResetGame.setVisibility(View.GONE);
                break;
            case 2:
                tvRoomTitle.setText("📍 Stage 2: Guard Room");
                tvRoomDescription.setText("Agent " + agentName + ", you slipped out of your cell and reached the Guard Room. Two guards are resting at the console table.");
                btnChoice1.setText("Sneak Quietly Past Guards");
                btnChoice2.setVisibility(View.GONE);
                btnResetGame.setVisibility(View.VISIBLE);
                break;
            case 3:
                tvRoomTitle.setText("📍 Stage 3: Barracks");
                tvRoomDescription.setText("You enter the barracks quarters. You notice lockers on the left and a hallway leading to the Mess Hall on the right.");
                btnChoice1.setText("Proceed to Mess Hall");
                btnChoice2.setText("Search Lockers for Gadgets");
                btnChoice2.setVisibility(View.VISIBLE);
                break;
            case 4:
                tvRoomTitle.setText("📍 Stage 4: Mess Hall");
                tvRoomDescription.setText("You reach the Mess Hall. On a table near the chef, you spot a Keycard Security Pass lying next to a radio!");
                btnChoice1.setText("Grab Keycard & Proceed to Armory");
                btnChoice2.setVisibility(View.GONE);
                break;
            case 5:
                tvRoomTitle.setText("📍 Stage 5: Armory");
                tvRoomDescription.setText("You unlock the Armory door. High-tech equipment and smoke grenades line the racks!");
                btnChoice1.setText("Grab Gadgets & Move to Computer Room");
                btnChoice2.setText("Inspect Security Console");
                btnChoice2.setVisibility(View.VISIBLE);
                break;
            case 6:
                tvRoomTitle.setText("📍 Stage 6: Computer Room & Tunnel");
                tvRoomDescription.setText("Inside the mainframe room, you hack the terminal to unlock the secret exit tunnel leading outside to the helipad!");
                btnChoice1.setText("Enter Secret Tunnel");
                btnChoice2.setVisibility(View.GONE);
                break;
            case 7:
                tvRoomTitle.setText("📍 Stage 7: Secret Tunnel Escape");
                tvRoomDescription.setText("You crawl through the emergency tunnel towards sunlight. Emergency sirens echo behind you!");
                btnChoice1.setText("Sprint to Helipad!");
                btnChoice2.setVisibility(View.GONE);
                break;
            case 8:
                tvRoomTitle.setText("🏆 VICTORY! Mission Accomplished!");
                tvRoomDescription.setText("Congratulations Agent " + agentName + "! You boarded the escape chopper with " + gadgetsFound + " gadgets collected. You successfully escaped the base!");
                btnChoice1.setText("Play Escape Mission Again");
                btnChoice2.setVisibility(View.GONE);
                break;
        }
    }

    private void resetGame() {
        currentStage = 1;
        agentName = "007";
        gadgetsFound = 0;
        hasSecurityPass = false;
        etAgentInput.setText("");
        etAgentInput.setVisibility(View.VISIBLE);
        tvAgentName.setText("007");
        updateUiState();
    }
}