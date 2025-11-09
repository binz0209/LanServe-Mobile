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
import com.example.lanserve.models.Proposal;
import com.example.lanserve.models.User;
import com.example.lanserve.utils.AuthManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProposalActivity extends AppCompatActivity {
    private EditText etCoverLetter, etBidAmount;
    private Button btnSubmit;
    private ProgressBar progressBar;
    private AuthManager authManager;
    private String projectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_proposal);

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

        etCoverLetter = findViewById(R.id.etCoverLetter);
        etBidAmount = findViewById(R.id.etBidAmount);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);

        btnSubmit.setOnClickListener(v -> submitProposal());
    }

    private void submitProposal() {
        String coverLetter = etCoverLetter.getText().toString().trim();
        String bidAmountStr = etBidAmount.getText().toString().trim();

        if (coverLetter.isEmpty() || bidAmountStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double bidAmount = Double.parseDouble(bidAmountStr);
            if (bidAmount <= 0) {
                Toast.makeText(this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                return;
            }

            User currentUser = authManager.getUser();
            if (currentUser == null) {
                Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
                return;
            }

            progressBar.setVisibility(android.view.View.VISIBLE);
            btnSubmit.setEnabled(false);

            String authHeader = authManager.getAuthHeader();
            if (authHeader == null) return;

            Map<String, Object> proposalData = new HashMap<>();
            proposalData.put("ProjectId", projectId);
            proposalData.put("FreelancerId", currentUser.getId());
            proposalData.put("CoverLetter", coverLetter);
            proposalData.put("BidAmount", bidAmount);

            ApiService apiService = RetrofitClient.getInstance().getApiService();
            apiService.createProposal(authHeader, proposalData).enqueue(new Callback<Proposal>() {
                @Override
                public void onResponse(Call<Proposal> call, Response<Proposal> response) {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSubmit.setEnabled(true);

                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(ProposalActivity.this, "Gửi proposal thành công!", Toast.LENGTH_SHORT).show();
                        // After successful proposal, create or ensure a conversation between freelancer and project owner
                        ApiService api = RetrofitClient.getInstance().getApiService();
                        api.getProjectById(projectId).enqueue(new Callback<com.example.lanserve.models.Project>() {
                            @Override
                            public void onResponse(Call<com.example.lanserve.models.Project> call2, Response<com.example.lanserve.models.Project> resp2) {
                                if (resp2.isSuccessful() && resp2.body() != null) {
                                    com.example.lanserve.models.Project prj = resp2.body();
                                    String ownerId = prj.getOwnerId();
                                    String titleForConversation = prj.getTitle();
                                    User u = authManager.getUser();
                                    if (u != null && u.getFullName() != null && !u.getFullName().isEmpty()) {
                                        titleForConversation = prj.getTitle() + " - " + u.getFullName();
                                    }

                                    Map<String, Object> dto = new HashMap<>();
                                    dto.put("projectId", projectId);
                                    dto.put("receiverId", ownerId);
                                    dto.put("text", coverLetter);
                                    dto.put("conversationTitle", titleForConversation);
                                    api.createProposalMessage(authHeader, dto).enqueue(new Callback<com.example.lanserve.models.Message>() {
                                        @Override
                                        public void onResponse(Call<com.example.lanserve.models.Message> call3, Response<com.example.lanserve.models.Message> resp3) {
                                            // No-op; conversation ensured
                                        }

                                        @Override
                                        public void onFailure(Call<com.example.lanserve.models.Message> call3, Throwable t3) {
                                            // Ignore failure to not block UX
                                        }
                                    });
                                }
                                finish();
                            }

                            @Override
                            public void onFailure(Call<com.example.lanserve.models.Project> call2, Throwable t2) {
                                finish();
                            }
                        });
                    } else {
                        String errorMsg = "Gửi proposal thất bại";
                        if (response.errorBody() != null) {
                            try {
                                String errorBody = response.errorBody().string();
                                errorMsg += ": " + errorBody;
                            } catch (Exception e) {
                                errorMsg += " (Code: " + response.code() + ")";
                            }
                        }
                        Toast.makeText(ProposalActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Proposal> call, Throwable t) {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSubmit.setEnabled(true);
                    Toast.makeText(ProposalActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
        }
    }

}

