package com.example.showcase;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

// CreditsActivity - Displays author info, game instructions, and clickable sources
// Created by Nathaniel Pudleiner
public class CreditsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_credits);

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.creditsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Credits & Info");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvUrlAndroidDocs = findViewById(R.id.tvUrlAndroidDocs);
        TextView tvUrlStackOverflow = findViewById(R.id.tvUrlStackOverflow);
        TextView tvUrlGoogleFonts = findViewById(R.id.tvUrlGoogleFonts);

        // Click listeners to launch WebViewActivity
        tvUrlAndroidDocs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openWebView("https://developer.android.com");
            }
        });

        tvUrlStackOverflow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openWebView("https://stackoverflow.com");
            }
        });

        tvUrlGoogleFonts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openWebView("https://fonts.google.com/icons");
            }
        });
    }

    private void openWebView(String url) {
        Intent intent = new Intent(this, WebViewActivity.class);
        intent.putExtra("url", url);
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}