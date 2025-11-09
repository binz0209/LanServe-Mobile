package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import androidx.core.text.HtmlCompat;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lanserve.R;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.utils.AuthManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ConversationsActivity extends AppCompatActivity {
    private RecyclerView rvConversations;
    private ProgressBar progressBar;
    private AuthManager authManager;
    private ConversationsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversations);

        authManager = new AuthManager(this);
        rvConversations = findViewById(R.id.rvConversations);
        progressBar = findViewById(R.id.progressBar);

        adapter = new ConversationsAdapter(new ArrayList<>());
        rvConversations.setLayoutManager(new LinearLayoutManager(this));
        rvConversations.setAdapter(adapter);

        setupBottomNavigation();
        loadConversations();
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

    private void loadConversations() {
        String authHeader = authManager.getAuthHeader();
        if (authHeader == null) return;
        progressBar.setVisibility(View.VISIBLE);

        ApiService api = RetrofitClient.getInstance().getApiService();
        api.getMyConversations(authHeader).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.update(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private class ConversationsAdapter extends RecyclerView.Adapter<ConversationsAdapter.ViewHolder> {
        private List<Map<String, Object>> items;

        ConversationsAdapter(List<Map<String, Object>> items) {
            this.items = items;
        }

        void update(List<Map<String, Object>> newItems) {
            this.items = newItems;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversation, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Map<String, Object> item = items.get(position);
            String title = String.valueOf(item.getOrDefault("title", "Cuộc trò chuyện"));
            String lastRaw = String.valueOf(item.getOrDefault("lastMessage", ""));
            // Decode HTML entities and strip tags for preview
            CharSequence lastSpanned = HtmlCompat.fromHtml(lastRaw, HtmlCompat.FROM_HTML_MODE_COMPACT);
            String last = lastSpanned.toString().replaceAll("(?is)<[^>]+>", "").trim();
            String conversationKey = firstNonEmpty(item, "conversationKey", "key", "id");
            String receiverId = firstNonEmpty(item, "otherUserId", "userId", "receiverId");

            holder.tvTitle.setText(title);
            holder.tvSubtitle.setText(last);
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(ConversationsActivity.this, MessagesActivity.class);
                if (conversationKey != null) intent.putExtra("conversationKey", conversationKey);
                if (receiverId != null) intent.putExtra("receiverId", receiverId);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return items != null ? items.size() : 0;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvSubtitle;
            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvTitle);
                tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            }
        }
    }

    private String firstNonEmpty(Map<String, Object> map, String... keys) {
        for (String k : keys) {
            Object v = map.get(k);
            if (v != null) {
                String s = String.valueOf(v);
                if (s.trim().length() > 0 && !"null".equalsIgnoreCase(s)) return s;
            }
        }
        return null;
    }
}


