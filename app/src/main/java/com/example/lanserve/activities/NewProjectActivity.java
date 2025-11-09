package com.example.lanserve.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lanserve.R;
import com.example.lanserve.api.ApiService;
import com.example.lanserve.api.RetrofitClient;
import com.example.lanserve.models.Category;
import com.example.lanserve.models.Project;
import com.example.lanserve.models.User;
import com.example.lanserve.utils.AuthManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewProjectActivity extends AppCompatActivity {
    private EditText etTitle, etDescription, etBudgetAmount, etDeadline;
    private Spinner spinnerCategory;
    private Button btnSubmit;
    private ProgressBar progressBar;
    private AuthManager authManager;
    private List<Category> categories;
    private ArrayAdapter<Category> categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_project);

        authManager = new AuthManager(this);

        if (!authManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etBudgetAmount = findViewById(R.id.etBudgetAmount);
        etDeadline = findViewById(R.id.etDeadline);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);

        categories = new ArrayList<>();
        // Add placeholder item
        Category placeholder = new Category();
        placeholder.setName("--Chọn danh mục--");
        categories.add(placeholder);
        
        categoryAdapter = new ArrayAdapter<Category>(this, android.R.layout.simple_spinner_item, categories) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view.findViewById(android.R.id.text1);
                textView.setText(getItem(position).getName());
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view.findViewById(android.R.id.text1);
                textView.setText(getItem(position).getName());
                return view;
            }
        };
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        btnSubmit.setOnClickListener(v -> submitProject());

        // Show date picker for deadline, restrict to today -> future
        etDeadline.setFocusable(false);
        etDeadline.setOnClickListener(v -> showDatePicker());

        loadCategories();
    }

    private void showDatePicker() {
        Calendar now = Calendar.getInstance();
        android.app.DatePickerDialog dialog = new android.app.DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(Calendar.YEAR, year);
                    selected.set(Calendar.MONTH, month);
                    selected.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    etDeadline.setText(fmt.format(selected.getTime()));
                },
                now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)
        );
        // Only future dates including today
        dialog.getDatePicker().setMinDate(now.getTimeInMillis());
        dialog.show();
    }

    private void loadCategories() {
        ApiService apiService = RetrofitClient.getInstance().getApiService();
        apiService.getCategories().enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Category placeholder = categories.get(0); // Keep placeholder
                    categories.clear();
                    categories.add(placeholder);
                    categories.addAll(response.body());
                    categoryAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                Toast.makeText(NewProjectActivity.this, "Lỗi tải danh mục", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void submitProject() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String budgetAmountStr = etBudgetAmount.getText().toString().trim();
        String deadline = etDeadline.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || budgetAmountStr.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (spinnerCategory.getSelectedItemPosition() <= 0) {
            Toast.makeText(this, "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = authManager.getUser();
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        try {
            double budgetAmount = Double.parseDouble(budgetAmountStr);
            if (budgetAmount <= 0) {
                Toast.makeText(this, "Ngân sách phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                return;
            }
            
            // Try parsing with different formats
            Date deadlineDate = null;
            String[] dateFormats = {"yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy"};
            for (String format : dateFormats) {
                try {
                    deadlineDate = new SimpleDateFormat(format, Locale.getDefault()).parse(deadline);
                    break;
                } catch (Exception e) {
                    // Try next format
                }
            }
            
            if (deadlineDate == null) {
                Toast.makeText(this, "Định dạng ngày không hợp lệ. Vui lòng nhập yyyy-MM-dd", Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                return;
            }

            // Validate deadline is today or future
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);
            if (deadlineDate.before(today.getTime())) {
                Toast.makeText(this, "Deadline phải từ hôm nay trở đi", Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                return;
            }

            Project project = new Project();
            project.setOwnerId(user.getId());
            project.setTitle(title);
            project.setDescription(description);
            Category selectedCategory = categories.get(spinnerCategory.getSelectedItemPosition());
            if (selectedCategory.getId() != null) {
                project.setCategoryId(selectedCategory.getId());
            }
            project.setBudgetType("Fixed");
            project.setBudgetAmount(budgetAmount);
            project.setDeadline(deadlineDate);
            project.setStatus("Open");

            String authHeader = authManager.getAuthHeader();
            ApiService apiService = RetrofitClient.getInstance().getApiService();

            apiService.createProject(authHeader, project).enqueue(new Callback<Project>() {
                @Override
                public void onResponse(Call<Project> call, Response<Project> response) {
                    progressBar.setVisibility(View.GONE);
                    btnSubmit.setEnabled(true);

                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(NewProjectActivity.this, "Đăng dự án thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String errorMsg = "Đăng dự án thất bại";
                        if (response.errorBody() != null) {
                            try {
                                String errorBody = response.errorBody().string();
                                errorMsg += ": " + errorBody;
                            } catch (Exception e) {
                                errorMsg += " (Code: " + response.code() + ")";
                            }
                        }
                        Toast.makeText(NewProjectActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Project> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    btnSubmit.setEnabled(true);
                    Toast.makeText(NewProjectActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            progressBar.setVisibility(View.GONE);
            btnSubmit.setEnabled(true);
            Toast.makeText(this, "Dữ liệu không hợp lệ", Toast.LENGTH_SHORT).show();
        }
    }
}

