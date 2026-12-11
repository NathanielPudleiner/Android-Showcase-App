package com.example.showcase;

import android.os.Bundle;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Random;

// MadLibsFragment - Adapted directly from Nathaniel Pudleiner's Super Mad Libs 3000
public class MadLibsFragment extends Fragment {

    // Story Titles
    private static final String[] STORY_TITLES = {
        "🚀 SPACE ADVENTURE!!!",
        "🦁 CRAZY ZOO DAY!!!",
        "🔮 SECRET MAGIC RECIPE!!!"
    };

    // Story Templates authored by Nathaniel
    private static final String[] STORY_TEMPLATES = {
        "Captain %1$s set off on a perilous space mission to %2$s. Armed with %7$s %6$s and a %3$s spaceship, the intrepid crew began %5$s through deep space. Suddenly, a wild %4$s appeared in their path! Captain %1$s shouted, '%8$s!' and engaged the warp drive to safely escape.",
        "Yesterday, %1$s took an exciting trip to %2$s to observe %7$s rare animals. The most bizarre creature was a %3$s %4$s that would not stop %5$s! Nearby, a crowd of %6$s started making funny noises. %1$s gasped, '%8$s!' and snapped a quick photo of the hilarious moment.",
        "Chef %1$s decided to cook a legendary feast in %2$s. The mystical recipe called for %7$s fresh %6$s and one %3$s %4$s. After %5$s all ingredients together in a glowing cauldron, a colorful cloud of smoke burst out! Chef %1$s yelled, '%8$s!' as the marvelous creation was finally served."
    };

    // Containers
    private ScrollView mainScrollView;
    private LinearLayout layoutSelectionStage;
    private LinearLayout layoutInputStage;
    private LinearLayout layoutOutputStage;

    // Cards
    private MaterialCardView cardStory1;
    private MaterialCardView cardStory2;
    private MaterialCardView cardStory3;
    private MaterialCardView cardStoryRandom;

    // Input Views
    private TextView tvSelectedStoryTitle;
    private final TextInputLayout[] textInputLayouts = new TextInputLayout[8];
    private final TextInputEditText[] textInputEditTexts = new TextInputEditText[8];
    private Button btnGenerateStory;
    private Button btnBackToSelection;

    // Output Views
    private TextView tvOutputStoryTitle;
    private TextView tvCompletedStory;
    private Button btnStartOver;

    // State Tracking
    private int selectedStoryIndex = -1;
    private final Random random = new Random();

    public MadLibsFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mad_libs, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mainScrollView = view.findViewById(R.id.main_scroll_view);

        // Stage Containers
        layoutSelectionStage = view.findViewById(R.id.layout_selection_stage);
        layoutInputStage = view.findViewById(R.id.layout_input_stage);
        layoutOutputStage = view.findViewById(R.id.layout_output_stage);

        // Selection Cards
        cardStory1 = view.findViewById(R.id.card_story_1);
        cardStory2 = view.findViewById(R.id.card_story_2);
        cardStory3 = view.findViewById(R.id.card_story_3);
        cardStoryRandom = view.findViewById(R.id.card_story_random);

        // Input Controls
        tvSelectedStoryTitle = view.findViewById(R.id.tv_selected_story_title);
        btnGenerateStory = view.findViewById(R.id.btn_generate_story);
        btnBackToSelection = view.findViewById(R.id.btn_back_to_selection);

        textInputLayouts[0] = view.findViewById(R.id.til_input_1);
        textInputLayouts[1] = view.findViewById(R.id.til_input_2);
        textInputLayouts[2] = view.findViewById(R.id.til_input_3);
        textInputLayouts[3] = view.findViewById(R.id.til_input_4);
        textInputLayouts[4] = view.findViewById(R.id.til_input_5);
        textInputLayouts[5] = view.findViewById(R.id.til_input_6);
        textInputLayouts[6] = view.findViewById(R.id.til_input_7);
        textInputLayouts[7] = view.findViewById(R.id.til_input_8);

        textInputEditTexts[0] = view.findViewById(R.id.et_input_1);
        textInputEditTexts[1] = view.findViewById(R.id.et_input_2);
        textInputEditTexts[2] = view.findViewById(R.id.et_input_3);
        textInputEditTexts[3] = view.findViewById(R.id.et_input_4);
        textInputEditTexts[4] = view.findViewById(R.id.et_input_5);
        textInputEditTexts[5] = view.findViewById(R.id.et_input_6);
        textInputEditTexts[6] = view.findViewById(R.id.et_input_7);
        textInputEditTexts[7] = view.findViewById(R.id.et_input_8);

        // Output Controls
        tvOutputStoryTitle = view.findViewById(R.id.tv_output_story_title);
        tvCompletedStory = view.findViewById(R.id.tv_completed_story);
        btnStartOver = view.findViewById(R.id.btn_start_over);

        // Click listeners
        cardStory1.setOnClickListener(v -> selectStory(0));
        cardStory2.setOnClickListener(v -> selectStory(1));
        cardStory3.setOnClickListener(v -> selectStory(2));
        cardStoryRandom.setOnClickListener(v -> selectStory(-1));

        btnGenerateStory.setOnClickListener(v -> generateStory());
        btnBackToSelection.setOnClickListener(v -> showSelectionStage());
        btnStartOver.setOnClickListener(v -> resetApp());

        showSelectionStage();
    }

    private void showSelectionStage() {
        layoutSelectionStage.setVisibility(View.VISIBLE);
        layoutInputStage.setVisibility(View.GONE);
        layoutOutputStage.setVisibility(View.GONE);
        scrollToTop();
    }

    private void selectStory(int storyIndex) {
        this.selectedStoryIndex = storyIndex;

        if (storyIndex == -1) {
            tvSelectedStoryTitle.setText(getString(R.string.title_random_story));
        } else {
            tvSelectedStoryTitle.setText(getString(R.string.story_title_format, STORY_TITLES[storyIndex]));
        }

        layoutSelectionStage.setVisibility(View.GONE);
        layoutInputStage.setVisibility(View.VISIBLE);
        layoutOutputStage.setVisibility(View.GONE);
        scrollToTop();
    }

    private void generateStory() {
        boolean isAllInputValid = true;
        String[] userInputs = new String[8];

        for (int i = 0; i < 8; i++) {
            Editable editable = textInputEditTexts[i].getText();
            String text = (editable != null) ? editable.toString().trim() : "";
            if (text.isEmpty()) {
                textInputLayouts[i].setError(getString(R.string.input_required_error));
                isAllInputValid = false;
            } else {
                textInputLayouts[i].setError(null);
                userInputs[i] = text;
            }
        }

        if (!isAllInputValid) {
            if (getContext() != null) {
                Toast.makeText(getContext(), R.string.validation_error, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        int finalStoryIndex = selectedStoryIndex;
        if (finalStoryIndex == -1) {
            finalStoryIndex = random.nextInt(STORY_TEMPLATES.length);
        }

        String completedStory = String.format(
            STORY_TEMPLATES[finalStoryIndex],
            (Object[]) userInputs
        );

        tvOutputStoryTitle.setText(STORY_TITLES[finalStoryIndex]);
        tvCompletedStory.setText(completedStory);

        layoutSelectionStage.setVisibility(View.GONE);
        layoutInputStage.setVisibility(View.GONE);
        layoutOutputStage.setVisibility(View.VISIBLE);
        scrollToTop();
    }

    private void resetApp() {
        for (int i = 0; i < 8; i++) {
            if (textInputEditTexts[i] != null) {
                textInputEditTexts[i].setText("");
            }
            if (textInputLayouts[i] != null) {
                textInputLayouts[i].setError(null);
            }
        }

        selectedStoryIndex = -1;
        showSelectionStage();
    }

    private void scrollToTop() {
        if (mainScrollView != null) {
            mainScrollView.post(() -> mainScrollView.smoothScrollTo(0, 0));
        }
    }
}