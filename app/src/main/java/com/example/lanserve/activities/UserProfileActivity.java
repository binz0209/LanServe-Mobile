package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lanserve.R;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.models.User;
import com.example.lanserve.models.UserProfile;
import com.example.lanserve.utils.AuthManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserProfileActivity extends AppCompatActivity {
    private TextView tvName, tvEmail, tvTitle, tvBio, tvLocation, tvHourlyRate;
    private Button btnMessage, btnViewPortfolio;
    private ProgressBar progressBar;
    private RecyclerView rvSkills, rvReviews;
    private AuthManager authManager;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        userId = getIntent().getStringExtra("userId");
        if (userId == null) {
            finish();
            return;
        }

        authManager = new AuthManager(this);
        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvTitle = findViewById(R.id.tvTitle);
        tvBio = findViewById(R.id.tvBio);
        tvLocation = findViewById(R.id.tvLocation);
        tvHourlyRate = findViewById(R.id.tvHourlyRate);
        btnMessage = findViewById(R.id.btnMessage);
        btnViewPortfolio = findViewById(R.id.btnViewPortfolio);
        progressBar = findViewById(R.id.progressBar);
        rvSkills = findViewById(R.id.rvSkills);
        rvReviews = findViewById(R.id.rvReviews);

        rvSkills.setLayoutManager(new LinearLayoutManager(this));
        rvReviews.setLayoutManager(new LinearLayoutManager(this));

        btnMessage.setOnClickListener(v -> {
            Intent intent = new Intent(this, MessagesActivity.class);
            intent.putExtra("receiverId", userId);
            startActivity(intent);
        });

        loadUserProfile();
    }

    private void loadUserProfile() {
        progressBar.setVisibility(android.view.View.VISIBLE);
        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        
        // Load user basic info first (always available)
        apiService.getUserById(authHeader, userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    if (user.getFullName() != null) tvName.setText(user.getFullName());
                    if (user.getEmail() != null) tvEmail.setText(user.getEmail());
                }
                
                // Then try to load user profile (may not exist)
                apiService.getUserProfile(authHeader, userId).enqueue(new Callback<UserProfile>() {
                    @Override
                    public void onResponse(Call<UserProfile> call, Response<UserProfile> response) {
                        progressBar.setVisibility(android.view.View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            UserProfile profile = response.body();
                            displayProfile(profile);
                        } else if (response.code() == 404) {
                            // Profile doesn't exist yet, that's okay
                            tvTitle.setText("Chưa có tiêu đề");
                            tvBio.setText("Chưa có mô tả");
                        }
                    }

                    @Override
                    public void onFailure(Call<UserProfile> call, Throwable t) {
                        progressBar.setVisibility(android.view.View.GONE);
                        android.util.Log.e("UserProfile", "Error loading profile: " + t.getMessage());
                    }
                });
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                android.util.Log.e("UserProfile", "Error loading user: " + t.getMessage());
            }
        });
    }

    private void displayProfile(UserProfile profile) {
        if (profile == null) return;

        if (profile.getTitle() != null) tvTitle.setText(profile.getTitle());
        if (profile.getBio() != null) tvBio.setText(profile.getBio());
        if (profile.getLocation() != null) tvLocation.setText(profile.getLocation());
        if (profile.getHourlyRate() != null) {
            tvHourlyRate.setText(String.format("%,.0f VNĐ/giờ", profile.getHourlyRate()));
        }
    }

}

