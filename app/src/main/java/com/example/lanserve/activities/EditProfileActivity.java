package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lanserve.R;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.models.User;
import com.example.lanserve.models.UserProfile;
import com.example.lanserve.utils.AuthManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {
    private EditText etTitle, etBio, etLocation, etHourlyRate;
    private Button btnSave;
    private ProgressBar progressBar;
    private AuthManager authManager;
    private UserProfile existingProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        authManager = new AuthManager(this);
        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        etTitle = findViewById(R.id.etTitle);
        etBio = findViewById(R.id.etBio);
        etLocation = findViewById(R.id.etLocation);
        etHourlyRate = findViewById(R.id.etHourlyRate);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        btnSave.setOnClickListener(v -> saveProfile());

        loadProfile();
    }

    private void loadProfile() {
        User currentUser = authManager.getUser();
        if (currentUser == null) return;

        progressBar.setVisibility(android.view.View.VISIBLE);
        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getUserProfile(authHeader, currentUser.getId()).enqueue(new Callback<UserProfile>() {
            @Override
            public void onResponse(Call<UserProfile> call, Response<UserProfile> response) {
                progressBar.setVisibility(android.view.View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    existingProfile = response.body();
                    populateFields(existingProfile);
                }
            }

            @Override
            public void onFailure(Call<UserProfile> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
            }
        });
    }

    private void populateFields(UserProfile profile) {
        if (profile.getTitle() != null) etTitle.setText(profile.getTitle());
        if (profile.getBio() != null) etBio.setText(profile.getBio());
        if (profile.getLocation() != null) etLocation.setText(profile.getLocation());
        if (profile.getHourlyRate() != null) {
            etHourlyRate.setText(String.valueOf(profile.getHourlyRate()));
        }
    }

    private void saveProfile() {
        User currentUser = authManager.getUser();
        if (currentUser == null) return;

        String title = etTitle.getText().toString().trim();
        String bio = etBio.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String hourlyRateStr = etHourlyRate.getText().toString().trim();

        progressBar.setVisibility(android.view.View.VISIBLE);
        btnSave.setEnabled(false);

        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        UserProfile profile;
        if (existingProfile != null) {
            profile = existingProfile;
        } else {
            profile = new UserProfile();
            profile.setUserId(currentUser.getId());
        }

        profile.setTitle(title);
        profile.setBio(bio);
        profile.setLocation(location);
        if (!hourlyRateStr.isEmpty()) {
            try {
                profile.setHourlyRate(Double.parseDouble(hourlyRateStr));
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Giá theo giờ không hợp lệ", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(android.view.View.GONE);
                btnSave.setEnabled(true);
                return;
            }
        }

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        
        if (existingProfile != null) {
            // Update existing profile
            apiService.updateUserProfile(authHeader, existingProfile.getId(), profile).enqueue(new Callback<UserProfile>() {
                @Override
                public void onResponse(Call<UserProfile> call, Response<UserProfile> response) {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSave.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(EditProfileActivity.this, "Cập nhật hồ sơ thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String errorMsg = "Cập nhật thất bại";
                        if (response.errorBody() != null) {
                            try {
                                errorMsg += ": " + response.errorBody().string();
                            } catch (Exception e) {
                                errorMsg += " (Code: " + response.code() + ")";
                            }
                        }
                        Toast.makeText(EditProfileActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<UserProfile> call, Throwable t) {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(EditProfileActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Create new profile
            apiService.createUserProfile(authHeader, profile).enqueue(new Callback<UserProfile>() {
                @Override
                public void onResponse(Call<UserProfile> call, Response<UserProfile> response) {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSave.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(EditProfileActivity.this, "Tạo hồ sơ thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String errorMsg = "Tạo hồ sơ thất bại";
                        if (response.errorBody() != null) {
                            try {
                                errorMsg += ": " + response.errorBody().string();
                            } catch (Exception e) {
                                errorMsg += " (Code: " + response.code() + ")";
                            }
                        }
                        Toast.makeText(EditProfileActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<UserProfile> call, Throwable t) {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(EditProfileActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

}

