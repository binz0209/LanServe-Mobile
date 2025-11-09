package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.lanserve.R;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.adapters.MessageAdapter;
import com.example.lanserve.models.Message;
import com.example.lanserve.models.User;
import com.example.lanserve.utils.AuthManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MessagesActivity extends AppCompatActivity {
    private RecyclerView rvMessages;
    private EditText etMessage;
    private ImageButton btnSend;
    private ProgressBar progressBar;
    private AuthManager authManager;
    private String conversationKey;
    private String receiverId;
    private MessageAdapter messageAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        conversationKey = getIntent().getStringExtra("conversationKey");
        receiverId = getIntent().getStringExtra("receiverId");

        authManager = new AuthManager(this);
        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        progressBar = findViewById(R.id.progressBar);

        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        String currentUserId = authManager.getUser() != null ? authManager.getUser().getId() : null;
        messageAdapter = new MessageAdapter(currentUserId, new MessageAdapter.Listener() {
            @Override
            public void onAcceptProposal(String proposalId) {
                String token = authManager.getAuthHeader();
                if (token == null) return;
                RetrofitClient.getInstance().getApiService().acceptProposal(token, proposalId).enqueue(new Callback<java.util.Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<java.util.Map<String, Object>> call, Response<java.util.Map<String, Object>> response) {
                        Toast.makeText(MessagesActivity.this, response.isSuccessful() ? "Đã chấp nhận đề xuất" : "Chấp nhận thất bại", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(Call<java.util.Map<String, Object>> call, Throwable t) {
                        Toast.makeText(MessagesActivity.this, "Lỗi: "+t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onRejectProposal(String proposalId) {
                String token = authManager.getAuthHeader();
                if (token == null) return;
                // If owner: reject; if freelancer: cancel
                RetrofitClient.getInstance().getApiService().updateProposalStatus(token, proposalId, "Rejected").enqueue(new Callback<com.example.lanserve.models.Proposal>() {
                    @Override
                    public void onResponse(Call<com.example.lanserve.models.Proposal> call, Response<com.example.lanserve.models.Proposal> response) {
                        if (!response.isSuccessful()) {
                            // fallback: user might be freelancer; try cancel
                            RetrofitClient.getInstance().getApiService().cancelProposal(token, proposalId).enqueue(new Callback<java.util.Map<String, Object>>() {
                                @Override
                                public void onResponse(Call<java.util.Map<String, Object>> call2, Response<java.util.Map<String, Object>> res2) {
                                    Toast.makeText(MessagesActivity.this, res2.isSuccessful() ? "Đã hủy đề xuất" : "Từ chối/hủy thất bại", Toast.LENGTH_SHORT).show();
                                }
                                @Override
                                public void onFailure(Call<java.util.Map<String, Object>> call2, Throwable t2) {
                                    Toast.makeText(MessagesActivity.this, "Lỗi: "+t2.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else {
                            Toast.makeText(MessagesActivity.this, "Đã từ chối đề xuất", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<com.example.lanserve.models.Proposal> call, Throwable t) {
                        Toast.makeText(MessagesActivity.this, "Lỗi: "+t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onEditProposal(String proposalId) {
                android.widget.EditText input = new android.widget.EditText(MessagesActivity.this);
                input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(MessagesActivity.this)
                        .setTitle("Chỉnh sửa giá đề xuất")
                        .setView(input)
                        .setPositiveButton("Lưu", (d, w) -> {
                            String s = input.getText().toString().trim();
                            try {
                                double val = Double.parseDouble(s);
                                String token2 = authManager.getAuthHeader();
                                if (token2 == null) return;
                                java.util.Map<String, Double> body = new java.util.HashMap<>();
                                body.put("bidAmount", val);
                                RetrofitClient.getInstance().getApiService().editProposal(token2, proposalId, body).enqueue(new Callback<java.util.Map<String, Object>>() {
                                    @Override
                                    public void onResponse(Call<java.util.Map<String, Object>> call, Response<java.util.Map<String, Object>> response) {
                                        Toast.makeText(MessagesActivity.this, response.isSuccessful() ? "Đã cập nhật giá" : "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                                    }
                                    @Override
                                    public void onFailure(Call<java.util.Map<String, Object>> call, Throwable t) {
                                        Toast.makeText(MessagesActivity.this, "Lỗi: "+t.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                            } catch (Exception ignore) { }
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        rvMessages.setAdapter(messageAdapter);

        btnSend.setOnClickListener(v -> sendMessage());

        setupBottomNavigation();

        if (conversationKey != null) {
            loadMessages();
        } else {
            Toast.makeText(this, "Không xác định được hội thoại", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_messages);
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
                // Already on messages
                return true;
            } else if (id == R.id.nav_wallet) {
                Intent intent = new Intent(this, WalletActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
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

    private void loadMessages() {
        progressBar.setVisibility(android.view.View.VISIBLE);
        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getThread(authHeader, conversationKey).enqueue(new Callback<List<Message>>() {
            @Override
            public void onResponse(Call<List<Message>> call, Response<List<Message>> response) {
                progressBar.setVisibility(android.view.View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    messageAdapter.setMessages(response.body());
                    rvMessages.scrollToPosition(Math.max(0, response.body().size() - 1));

                    // Determine project owner to decide which actions are available in proposal cards
                    String projectId = extractFirstProjectIdFromMessages(response.body());
                    if (projectId != null) {
                        RetrofitClient.getInstance().getApiService().getProjectById(projectId).enqueue(new Callback<com.example.lanserve.models.Project>() {
                            @Override
                            public void onResponse(Call<com.example.lanserve.models.Project> call, Response<com.example.lanserve.models.Project> res) {
                                if (res.isSuccessful() && res.body() != null) {
                                    com.example.lanserve.models.Project p = res.body();
                                    boolean isOwner = authManager.getUser() != null && p.getOwnerId() != null && p.getOwnerId().equals(authManager.getUser().getId());
                                    messageAdapter.setIsProjectOwner(isOwner);
                                }
                            }

                            @Override
                            public void onFailure(Call<com.example.lanserve.models.Project> call, Throwable t) { }
                        });
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Message>> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(MessagesActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String extractFirstProjectIdFromMessages(List<Message> list) {
        if (list == null) return null;
        for (Message m : list) {
            String text = m.getText();
            if (text != null && text.contains("data-project-id")) {
                java.util.regex.Matcher mm = java.util.regex.Pattern.compile("data-project-id='(.*?)'").matcher(text);
                if (mm.find()) return mm.group(1);
            }
        }
        return null;
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        User currentUser = authManager.getUser();
        if (currentUser == null || receiverId == null) return;

        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;

        Map<String, String> messageData = new HashMap<>();
        if (conversationKey != null) {
            messageData.put("conversationKey", conversationKey);
        }
        messageData.put("receiverId", receiverId);
        messageData.put("text", text);

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.sendMessage(authHeader, messageData).enqueue(new Callback<Message>() {
            @Override
            public void onResponse(Call<Message> call, Response<Message> response) {
                if (response.isSuccessful()) {
                    etMessage.setText("");
                    loadMessages();
                } else {
                    Toast.makeText(MessagesActivity.this, "Gửi tin nhắn thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Message> call, Throwable t) {
                Toast.makeText(MessagesActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update bottom navigation highlight when returning to this activity
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_messages);
        }
    }
}

