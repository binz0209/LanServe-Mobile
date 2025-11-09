package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lanserve.R;
import com.example.lanserve.adapters.UserAdapter;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.models.User;
import com.example.lanserve.utils.AuthManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserSearchActivity extends AppCompatActivity {
    private EditText etSearch;
    private ImageButton btnSearch;
    private RecyclerView rvUsers;
    private UserAdapter userAdapter;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_search);

        authManager = new AuthManager(this);
        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        rvUsers = findViewById(R.id.rvUsers);

        userAdapter = new UserAdapter(new ArrayList<>(), user -> {
            // Navigate to user profile
            Intent intent = new Intent(this, UserProfileActivity.class);
            intent.putExtra("userId", user.getId());
            startActivity(intent);
        });

        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        rvUsers.setAdapter(userAdapter);

        btnSearch.setOnClickListener(v -> searchUsers());
        
        // Load all users initially
        loadUsers();
    }

    private void searchUsers() {
        String query = etSearch.getText().toString().trim();
        loadUsers(query);
    }

    private void loadUsers() {
        loadUsers("");
    }

    private void loadUsers(String query) {
        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getUsers(authHeader).enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<User> users = response.body();
                    
                    // Filter by query if provided
                    if (!query.isEmpty()) {
                        List<User> filteredUsers = new ArrayList<>();
                        for (User u : users) {
                            if (u.getFullName() != null && u.getFullName().toLowerCase().contains(query.toLowerCase())) {
                                filteredUsers.add(u);
                            }
                        }
                        users = filteredUsers;
                    }
                    
                    userAdapter.updateUsers(users);
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                // Handle error
            }
        });
    }

}

