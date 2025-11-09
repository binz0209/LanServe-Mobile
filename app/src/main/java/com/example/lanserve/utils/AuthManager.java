package com.example.lanserve.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.lanserve.models.User;
import com.google.gson.Gson;

public class AuthManager {
    private static final String PREF_NAME = "LanServeAuth";
    private static final String KEY_TOKEN = "access_token";
    private static final String KEY_USER = "user";

    private SharedPreferences prefs;
    private Gson gson;

    public AuthManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void saveUser(User user) {
        String userJson = gson.toJson(user);
        prefs.edit().putString(KEY_USER, userJson).apply();
    }

    public User getUser() {
        String userJson = prefs.getString(KEY_USER, null);
        if (userJson == null) return null;
        return gson.fromJson(userJson, User.class);
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }

    public void logout() {
        prefs.edit().clear().apply();
    }

    public String getAuthHeader() {
        String token = getToken();
        return token != null ? "Bearer " + token : null;
    }
}


