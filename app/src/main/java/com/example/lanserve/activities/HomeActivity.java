package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.lanserve.R;
import com.example.lanserve.adapters.CategoryAdapter;
import com.example.lanserve.adapters.ProjectAdapter;
import com.example.lanserve.adapters.UserAdapter;
import com.example.lanserve.models.Project;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.models.Category;
import com.example.lanserve.models.User;
import com.example.lanserve.utils.AuthManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {
    private RecyclerView rvCategories, rvFreelancers, rvProjects;
    private CategoryAdapter categoryAdapter;
    private UserAdapter userAdapter;
    private ProjectAdapter projectAdapter;
    private ProgressBar progressBar;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        authManager = new AuthManager(this);

        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        rvCategories = findViewById(R.id.rvCategories);
        rvFreelancers = findViewById(R.id.rvFreelancers);
        rvProjects = findViewById(R.id.rvProjects);
        progressBar = findViewById(R.id.progressBar);

        setupBottomNavigation();

        Button btnPostProject = findViewById(R.id.btnPostProject);
        Button btnFindFreelancer = findViewById(R.id.btnFindFreelancer);

        btnPostProject.setOnClickListener(v -> {
            startActivity(new Intent(this, NewProjectActivity.class));
        });

        btnFindFreelancer.setOnClickListener(v -> {
            startActivity(new Intent(this, UserSearchActivity.class));
        });

        setupRecyclerViews();
        loadData();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Already on home
                return true;
            } else if (id == R.id.nav_projects) {
                Intent intent = new Intent(this, ProjectsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (id == R.id.nav_messages) {
                Intent intent = new Intent(this, ConversationsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (id == R.id.nav_wallet) {
                Intent intent = new Intent(this, WalletActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    public void onBackPressed() {
        // Nếu đang ở HomeActivity và bấm back, thoát app
        moveTaskToBack(true);
    }

    private void setupRecyclerViews() {
        categoryAdapter = new CategoryAdapter(new ArrayList<>());
        rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        rvCategories.setAdapter(categoryAdapter);

        userAdapter = new UserAdapter(new ArrayList<>(), user -> {
            Intent intent = new Intent(this, UserProfileActivity.class);
            intent.putExtra("userId", user.getId());
            startActivity(intent);
        });
        rvFreelancers.setLayoutManager(new GridLayoutManager(this, 2));
        rvFreelancers.setAdapter(userAdapter);

        projectAdapter = new ProjectAdapter(new ArrayList<>(), project -> {
            Intent intent = new Intent(this, ProjectDetailActivity.class);
            intent.putExtra("projectId", project.getId());
            startActivity(intent);
        });
        rvProjects.setLayoutManager(new LinearLayoutManager(this));
        rvProjects.setAdapter(projectAdapter);
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        String authHeader = authManager.getAuthHeader();

        // Load categories
        apiService.getCategories().enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoryAdapter.updateCategories(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                // Handle error
            }
        });

        // Load users/freelancers
        if (authHeader != null) {
            apiService.getUsers(authHeader).enqueue(new Callback<List<User>>() {
                @Override
                public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null) {
                        List<User> users = response.body();
                        // Show only first 3
                        if (users.size() > 3) {
                            users = users.subList(0, 3);
                        }
                        userAdapter.updateUsers(users);
                    }
                }

                @Override
                public void onFailure(Call<List<User>> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                }
            });
        } else {
            progressBar.setVisibility(View.GONE);
        }

        // Load open projects
        apiService.getOpenProjects().enqueue(new Callback<List<Project>>() {
            @Override
            public void onResponse(Call<List<Project>> call, Response<List<Project>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Project> projects = response.body();
                    // Show only first 5
                    if (projects.size() > 5) {
                        projects = projects.subList(0, 5);
                    }
                    projectAdapter.updateProjects(projects);
                }
            }

            @Override
            public void onFailure(Call<List<Project>> call, Throwable t) {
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
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }
}

