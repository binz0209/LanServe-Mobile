package com.example.lanserve;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lanserve.activities.HomeActivity;
import com.example.lanserve.activities.LoginActivity;
import com.example.lanserve.utils.AuthManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        
        AuthManager authManager = new AuthManager(this);
        
        // Kiểm tra trạng thái đăng nhập
        if (authManager.isLoggedIn()) {
            startActivity(new Intent(this, HomeActivity.class));
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }
        
        finish();
    }
}
