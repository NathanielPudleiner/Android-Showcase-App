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

import java.util.Random;

// SciFiNameFragment - Adapted directly from Nathaniel Pudleiner's Sci-Fi Name Generator
public class SciFiNameFragment extends Fragment {

    private EditText etFirstName;
    private EditText etLastName;
    private EditText etCity;
    private EditText etSchool;
    private EditText etPet;
    private EditText etCharacter;
    private Button btnGenerate;
    private TextView tvResult;

    private final Random random = new Random();

    public SciFiNameFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sci_fi_name, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etFirstName = view.findViewById(R.id.etFirstName);
        etLastName = view.findViewById(R.id.etLastName);
        etCity = view.findViewById(R.id.etCity);
        etSchool = view.findViewById(R.id.etSchool);
        etPet = view.findViewById(R.id.etPet);
        etCharacter = view.findViewById(R.id.etCharacter);
        btnGenerate = view.findViewById(R.id.btnGenerateSciFi);
        tvResult = view.findViewById(R.id.tvSciFiResult);

        btnGenerate.setOnClickListener(v -> generateSciFiName());
    }

    private void generateSciFiName() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String school = etSchool.getText().toString().trim();
        String pet = etPet.getText().toString().trim();
        String character = etCharacter.getText().toString().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || city.isEmpty() ||
                school.isEmpty() || pet.isEmpty() || character.isEmpty()) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Please enter all fields!", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        // 1. SciFi First Name: first 2 chars of First Name + first 3 chars of Last Name
        String sciFiFirstPart1 = firstName.length() >= 2 ? firstName.substring(0, 2) : firstName;
        String sciFiFirstPart2 = lastName.length() >= 3 ? lastName.substring(0, 3) : lastName;
        String sciFiFirstName = capitalize(sciFiFirstPart1 + sciFiFirstPart2);

        // 2. SciFi Last Name: first 2 chars of City + first 3 chars of School
        String sciFiLastPart1 = city.length() >= 2 ? city.substring(0, 2) : city;
        String sciFiLastPart2 = school.length() >= 3 ? school.substring(0, 3) : school;
        String sciFiLastName = capitalize(sciFiLastPart1 + sciFiLastPart2);

        // 3. SciFi Origin: Random substring combination of Pet and Character
        int petStart = random.nextInt(pet.length());
        int petEnd = petStart + 1 + random.nextInt(pet.length() - petStart);
        String petSub = pet.substring(petStart, petEnd);

        int charStart = random.nextInt(character.length());
        int charEnd = charStart + 1 + random.nextInt(character.length() - charStart);
        String charSub = character.substring(charStart, charEnd);

        String sciFiOrigin = capitalize(petSub + charSub);

        String finalResult = "Welcome, Commander " + sciFiFirstName + " " + sciFiLastName + " from the planet " + sciFiOrigin + "!";
        tvResult.setText(finalResult);
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}