package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lanserve.R;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.models.Project;
import com.example.lanserve.models.Proposal;
import com.example.lanserve.models.User;
import com.example.lanserve.utils.AuthManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProjectDetailActivity extends AppCompatActivity {
    private TextView tvTitle, tvDescription, tvBudget, tvDeadline, tvStatus;
    private Button btnSubmitProposal;
    private ProgressBar progressBar;
    private RecyclerView rvProposals;
    private AuthManager authManager;
    private Project project;
    private String projectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        projectId = getIntent().getStringExtra("projectId");
        if (projectId == null) {
            finish();
            return;
        }

        authManager = new AuthManager(this);
        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvBudget = findViewById(R.id.tvBudget);
        tvDeadline = findViewById(R.id.tvDeadline);
        tvStatus = findViewById(R.id.tvStatus);
        btnSubmitProposal = findViewById(R.id.btnSubmitProposal);
        progressBar = findViewById(R.id.progressBar);
        rvProposals = findViewById(R.id.rvProposals);

        rvProposals.setLayoutManager(new LinearLayoutManager(this));

        btnSubmitProposal.setOnClickListener(v -> {
            // Navigate to submit proposal
            Intent intent = new Intent(this, ProposalActivity.class);
            intent.putExtra("projectId", projectId);
            startActivity(intent);
        });

        loadProjectDetails();
        loadProposals();
    }

    private void loadProjectDetails() {
        progressBar.setVisibility(android.view.View.VISIBLE);
        ApiService apiService = RetrofitClient.getInstance().getApiService();
        android.util.Log.d("ProjectDetail", "Loading project with ID: " + projectId);
        
        apiService.getProjectById(projectId).enqueue(new Callback<Project>() {
            @Override
            public void onResponse(Call<Project> call, Response<Project> response) {
                progressBar.setVisibility(android.view.View.GONE);
                android.util.Log.d("ProjectDetail", "Response code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    project = response.body();
                    android.util.Log.d("ProjectDetail", "Loaded project: " + (project != null ? project.getTitle() : "null"));
                    if (project != null && project.getTitle() != null) {
                        displayProject();
                    } else {
                        android.util.Log.e("ProjectDetail", "Project data is null or incomplete");
                        Toast.makeText(ProjectDetailActivity.this, "Dữ liệu dự án không hợp lệ", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Không tải được dự án (Code: " + response.code() + ")";
                    if (response.errorBody() != null) {
                        try {
                            errorMsg = response.errorBody().string();
                            android.util.Log.e("ProjectDetail", "Error body: " + errorMsg);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(ProjectDetailActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    android.util.Log.e("ProjectDetail", "Error response: " + response.code() + " - " + errorMsg);
                }
            }

            @Override
            public void onFailure(Call<Project> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                android.util.Log.e("ProjectDetail", "Failure: " + t.getMessage(), t);
                Toast.makeText(ProjectDetailActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayProject() {
        if (project == null) return;

        tvTitle.setText(project.getTitle());
        tvDescription.setText(project.getDescription());
        tvBudget.setText(String.format(Locale.getDefault(), "%,.0f VNĐ", project.getBudgetAmount()));
        if (project.getDeadline() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            tvDeadline.setText(sdf.format(project.getDeadline()));
        }
        tvStatus.setText(project.getStatus());

        // Kiểm tra xem user hiện tại có phải là owner không
        try {
            User currentUser = authManager.getUser();
            if (currentUser != null && currentUser.getId() != null && !currentUser.getId().isEmpty()) {
                if (project.getOwnerId() != null && project.getOwnerId().equals(currentUser.getId())) {
                    btnSubmitProposal.setVisibility(android.view.View.GONE);
                }
            } else {
                // Nếu không lấy được user, thử load lại từ API
                loadCurrentUserInfo();
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Nếu có lỗi, không làm gì cả, vẫn hiển thị nút Submit Proposal
        }
    }

    private void loadCurrentUserInfo() {
        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        // Thử lấy email từ token để tìm user chính xác hơn
        String emailTemp = null;
        try {
            String token = authManager.getToken();
            if (token != null) {
                String[] parts = token.split("\\.");
                if (parts.length > 1) {
                    String payload = new String(android.util.Base64.decode(parts[1], android.util.Base64.DEFAULT));
                    com.google.gson.JsonObject jsonObject = com.google.gson.JsonParser.parseString(payload).getAsJsonObject();
                    if (jsonObject.has("email")) {
                        emailTemp = jsonObject.get("email").getAsString();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        final String emailFromToken = emailTemp;

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getUsers(authHeader).enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<User> users = response.body();
                    User currentUser = null;
                    
                    // Nếu có email từ token, tìm user theo email
                    if (emailFromToken != null && !emailFromToken.isEmpty()) {
                        for (User user : users) {
                            if (user.getEmail() != null && user.getEmail().equalsIgnoreCase(emailFromToken)) {
                                currentUser = user;
                                break;
                            }
                        }
                    }
                    
                    // Nếu không tìm thấy, lấy user đầu tiên (fallback)
                    if (currentUser == null && !users.isEmpty()) {
                        currentUser = users.get(0);
                    }
                    
                    if (currentUser != null) {
                        authManager.saveUser(currentUser);
                        
                        // Kiểm tra lại owner
                        if (project != null && project.getOwnerId() != null && 
                            currentUser.getId() != null && project.getOwnerId().equals(currentUser.getId())) {
                            btnSubmitProposal.setVisibility(android.view.View.GONE);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                // Ignore error
            }
        });
    }

    private void loadProposals() {
        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getProposalsByProject(authHeader, projectId).enqueue(new Callback<List<Proposal>>() {
            @Override
            public void onResponse(Call<List<Proposal>> call, Response<List<Proposal>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // TODO: Create ProposalAdapter and set it to RecyclerView
                    // For now, just show count
                }
            }

            @Override
            public void onFailure(Call<List<Proposal>> call, Throwable t) {
                // Handle error
            }
        });
    }

}

