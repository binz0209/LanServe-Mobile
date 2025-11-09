package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lanserve.R;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.models.AuthRequest;
import com.example.lanserve.models.AuthResponse;
import com.example.lanserve.models.User;
import com.example.lanserve.utils.AuthManager;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ProgressBar progressBar;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authManager = new AuthManager(this);

        // Nếu đã đăng nhập, chuyển đến Home
        if (authManager.isLoggedIn()) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> performLogin());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        AuthRequest request = new AuthRequest(email, password);
        ApiService apiService = RetrofitClient.getInstance().getApiService();

        apiService.login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    authManager.saveToken(authResponse.getAccessToken());

                    // Decode JWT để lấy user info (simple approach)
                    try {
                        String token = authResponse.getAccessToken();
                        String[] parts = token.split("\\.");
                        if (parts.length > 1) {
                            String payload = new String(android.util.Base64.decode(parts[1], android.util.Base64.DEFAULT));
                            JsonObject jsonObject = JsonParser.parseString(payload).getAsJsonObject();
                            
                            User user = new User();
                            // Try different possible claim names for user ID
                            if (jsonObject.has("sub")) {
                                user.setId(jsonObject.get("sub").getAsString());
                            } else if (jsonObject.has("nameid")) {
                                user.setId(jsonObject.get("nameid").getAsString());
                            } else if (jsonObject.has("userId")) {
                                user.setId(jsonObject.get("userId").getAsString());
                            } else if (jsonObject.has("id")) {
                                user.setId(jsonObject.get("id").getAsString());
                            } else if (jsonObject.has("http://schemas.xmlsoap.org/ws/2005/05/identity/claims/nameidentifier")) {
                                user.setId(jsonObject.get("http://schemas.xmlsoap.org/ws/2005/05/identity/claims/nameidentifier").getAsString());
                            }
                            
                            if (jsonObject.has("email")) {
                                user.setEmail(jsonObject.get("email").getAsString());
                            } else {
                                user.setEmail(email);
                            }
                            
                            if (jsonObject.has("role")) {
                                user.setRole(jsonObject.get("role").getAsString());
                            } else {
                                user.setRole("User");
                            }
                            
                            if (jsonObject.has("name")) {
                                user.setFullName(jsonObject.get("name").getAsString());
                            } else if (jsonObject.has("fullName")) {
                                user.setFullName(jsonObject.get("fullName").getAsString());
                            } else {
                                user.setFullName(user.getEmail());
                            }
                            
                            // Nếu vẫn chưa có userId, sau khi đăng nhập sẽ gọi API để lấy
                            authManager.saveUser(user);
                            
                            // Nếu userId vẫn null, gọi API để lấy thông tin user
                            if (user.getId() == null || user.getId().isEmpty()) {
                                loadUserInfoAfterLogin(token);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        // Fallback: gọi API để lấy user info
                        loadUserInfoAfterLogin(authResponse.getAccessToken());
                    }

                    Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Đăng nhập thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUserInfoAfterLogin(String token) {
        ApiService apiService = RetrofitClient.getInstance().getApiService();
        String authHeader = "Bearer " + token;
        
        // Thử lấy danh sách users và tìm user theo email
        apiService.getUsers(authHeader).enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<User> users = response.body();
                    // Tìm user theo email đã đăng nhập
                    String loginEmail = etEmail.getText().toString().trim().toLowerCase();
                    for (User user : users) {
                        if (user.getEmail() != null && user.getEmail().toLowerCase().equals(loginEmail)) {
                            authManager.saveUser(user);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                // Ignore error, user will be loaded when needed
            }
        });
    }
}


