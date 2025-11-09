package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.lanserve.R;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.models.User;
import com.example.lanserve.models.Wallet;
import com.example.lanserve.utils.AuthManager;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WalletActivity extends AppCompatActivity {
    private TextView tvBalance;
    private Button btnTopUp;
    private ProgressBar progressBar;
    private RecyclerView rvTransactions;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        authManager = new AuthManager(this);
        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvBalance = findViewById(R.id.tvBalance);
        btnTopUp = findViewById(R.id.btnTopUp);
        progressBar = findViewById(R.id.progressBar);
        rvTransactions = findViewById(R.id.rvTransactions);

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));

        btnTopUp.setOnClickListener(v -> {
            // TODO: Open top-up dialog/fragment
            Toast.makeText(this, "Tính năng nạp tiền sẽ sớm có", Toast.LENGTH_SHORT).show();
        });

        setupBottomNavigation();

        loadWallet();
        loadTransactions();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_wallet);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_projects) {
                Intent intent = new Intent(this, MyProjectsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_messages) {
                Intent intent = new Intent(this, MessagesActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_wallet) {
                // Already on wallet
                return true;
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadWallet() {
        progressBar.setVisibility(android.view.View.VISIBLE);
        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getMyWallet(authHeader).enqueue(new Callback<Wallet>() {
            @Override
            public void onResponse(Call<Wallet> call, Response<Wallet> response) {
                progressBar.setVisibility(android.view.View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    Wallet wallet = response.body();
                    NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.getDefault());
                    String formatted = String.format(Locale.getDefault(), "%,d VNĐ", wallet.getBalance());
                    tvBalance.setText(formatted);
                } else {
                    Toast.makeText(WalletActivity.this, "Không tải được ví", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Wallet> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(WalletActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTransactions() {
        User currentUser = authManager.getUser();
        if (currentUser == null) return;

        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getTopupHistory(authHeader, currentUser.getId(), 20, "desc").enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // TODO: Create TransactionAdapter and set it to RecyclerView
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                // Handle error
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update bottom navigation highlight when returning to this activity
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_wallet);
        }
    }
}

