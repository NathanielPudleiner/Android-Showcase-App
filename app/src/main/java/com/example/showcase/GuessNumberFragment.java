package com.example.showcase;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

// GuessNumberFragment - Mini-Game Logic
// Created by Nathaniel Pudleiner
public class GuessNumberFragment extends Fragment {

    private static final String PREFS_NAME = "GuessNumberPrefs";
    private static final String KEY_HIGH_SCORE = "high_score";

    // Game variables
    private int secretNum;
    private int strikes;
    private int score;
    private int highScore;
    private boolean isGameOver;

    // UI Elements
    private TextView tvStrikes;
    private TextView tvScore;
    private TextView tvHighScore;
    private TextView tvFeedback;
    private EditText etGuess;
    private Button btnSubmit;
    private Button btnNewGame;
    private ImageView imgGameResult;

    public GuessNumberFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_guess_number, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Bind layout views
        tvStrikes = view.findViewById(R.id.tvStrikes);
        tvScore = view.findViewById(R.id.tvScore);
        tvHighScore = view.findViewById(R.id.tvHighScore);
        tvFeedback = view.findViewById(R.id.tvFeedback);
        etGuess = view.findViewById(R.id.etGuess);
        btnSubmit = view.findViewById(R.id.btnSubmitGuess);
        btnNewGame = view.findViewById(R.id.btnNewGame);
        imgGameResult = view.findViewById(R.id.imgGameResult);

        // Load saved High Score from SharedPreferences
        loadHighScore();

        // Start initial game
        startNewGame(true);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkGuess();
            }
        });

        btnNewGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reset score when player manually starts a brand new game session
                score = 0;
                startNewGame(false);
            }
        });
    }

    // Method to start a new game round
    private void startNewGame(boolean isInitialLoad) {
        secretNum = (int) (Math.random() * 100) + 1; // 1 to 100
        strikes = 10;
        isGameOver = false;

        if (isInitialLoad) {
            score = 0;
        }

        tvStrikes.setText(String.valueOf(strikes));
        tvScore.setText(String.valueOf(score));
        tvHighScore.setText(String.valueOf(highScore));
        tvFeedback.setText("Enter your guess (1 - 100)");
        tvFeedback.setTextColor(getResources().getColor(R.color.navy_primary, null));
        etGuess.setText("");
        etGuess.setEnabled(true);
        btnSubmit.setEnabled(true);
        imgGameResult.setImageResource(R.drawable.ic_game_target);
    }

    // Method to evaluate user guess
    private void checkGuess() {
        if (isGameOver) {
            Toast.makeText(getContext(), "Game over! Click New Game to play again.", Toast.LENGTH_SHORT).show();
            return;
        }

        String input = etGuess.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a valid number!", Toast.LENGTH_SHORT).show();
            return;
        }

        int userGuess;
        try {
            userGuess = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid number format!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userGuess < 1 || userGuess > 100) {
            Toast.makeText(getContext(), "Guess must be between 1 and 100!", Toast.LENGTH_SHORT).show();
            return;
        }

        etGuess.setText("");

        if (userGuess == secretNum) {
            // YOU GOT IT! WIN!
            int roundPoints = 50 + (strikes * 5);
            score += roundPoints;

            tvFeedback.setText("You got it! +" + roundPoints + " points!");
            tvFeedback.setTextColor(getResources().getColor(R.color.green_success, null));
            imgGameResult.setImageResource(R.drawable.ic_win_trophy);

            tvScore.setText(String.valueOf(score));

            // Check High Score
            if (score > highScore) {
                highScore = score;
                tvHighScore.setText(String.valueOf(highScore));
                saveHighScore(highScore);
            }

            Toast.makeText(getContext(), "Correct! Starting next round...", Toast.LENGTH_SHORT).show();

            // Auto reset for next round after a brief moment (or immediate reset parameters)
            etGuess.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isAdded()) {
                        startNextRoundAfterWin();
                    }
                }
            }, 1800);

        } else {
            // INCORRECT GUESS
            strikes--;
            tvStrikes.setText(String.valueOf(strikes));

            if (userGuess > secretNum) {
                tvFeedback.setText("Too high!");
                tvFeedback.setTextColor(getResources().getColor(R.color.red_danger, null));
            } else {
                tvFeedback.setText("Too low!");
                tvFeedback.setTextColor(getResources().getColor(R.color.red_danger, null));
            }

            // Check if game over
            if (strikes <= 0) {
                isGameOver = true;
                tvFeedback.setText("Game Over! Secret was " + secretNum);
                tvFeedback.setTextColor(getResources().getColor(R.color.red_danger, null));
                imgGameResult.setImageResource(R.drawable.ic_game_over_skull);
                etGuess.setEnabled(false);
                btnSubmit.setEnabled(false);
            }
        }
    }

    private void startNextRoundAfterWin() {
        secretNum = (int) (Math.random() * 100) + 1;
        strikes = 10;
        isGameOver = false;

        tvStrikes.setText(String.valueOf(strikes));
        tvFeedback.setText("Guess the next secret number!");
        tvFeedback.setTextColor(getResources().getColor(R.color.navy_primary, null));
        imgGameResult.setImageResource(R.drawable.ic_game_target);
        etGuess.setEnabled(true);
        btnSubmit.setEnabled(true);
    }

    private void loadHighScore() {
        if (getActivity() != null) {
            SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            highScore = prefs.getInt(KEY_HIGH_SCORE, 0);
        }
    }

    private void saveHighScore(int newHighScore) {
        if (getActivity() != null) {
            SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(KEY_HIGH_SCORE, newHighScore);
            editor.apply();
        }
    }
}