package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.lanserve.R;
import com.example.lanserve.models.User;
import com.example.lanserve.utils.AuthManager;

public class ProfileActivity extends AppCompatActivity {
    private TextView tvName, tvEmail;
    private Button btnMyProjects, btnWallet, btnMessages, btnLogout;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        authManager = new AuthManager(this);

        if (!authManager.isLoggedIn()) {
            finish();
            return;
        }

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        btnMyProjects = findViewById(R.id.btnMyProjects);
        btnWallet = findViewById(R.id.btnWallet);
        btnMessages = findViewById(R.id.btnMessages);
        btnLogout = findViewById(R.id.btnLogout);

        User user = authManager.getUser();
        if (user != null) {
            if (user.getFullName() != null && !user.getFullName().isEmpty()) {
                tvName.setText(user.getFullName());
            } else if (user.getEmail() != null) {
                tvName.setText(user.getEmail());
            }
            if (user.getEmail() != null) {
                tvEmail.setText(user.getEmail());
            }
        }

        btnMyProjects.setOnClickListener(v -> {
            startActivity(new Intent(this, MyProjectsActivity.class));
        });

        btnWallet.setOnClickListener(v -> {
            startActivity(new Intent(this, WalletActivity.class));
        });

        btnMessages.setOnClickListener(v -> {
            startActivity(new Intent(this, ConversationsActivity.class));
        });

        // Add edit profile button
        Button btnEditProfile = findViewById(R.id.btnEditProfile);
        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> {
                startActivity(new Intent(this, EditProfileActivity.class));
            });
        }

        // Logout button
        btnLogout.setOnClickListener(v -> {
            authManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update bottom navigation highlight when returning to this activity
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_profile);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_projects) {
                Intent intent = new Intent(this, ProjectsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_messages) {
                Intent intent = new Intent(this, ConversationsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_wallet) {
                Intent intent = new Intent(this, WalletActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                // Already on profile
                return true;
            }
            return false;
        });
    }

}


