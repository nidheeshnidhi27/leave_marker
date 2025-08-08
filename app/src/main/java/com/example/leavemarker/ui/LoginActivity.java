package com.example.leavemarker.ui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.leavemarker.R;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.*;

public class LoginActivity extends AppCompatActivity {
    EditText etUsername, etPassword;
    Button btnLogin;
    TextView tvRegister;
    DatabaseReference usersRef;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /*getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                        android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );*/
        SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        String role = prefs.getString("role", null);
        String userId = prefs.getString("userId", null);
        if (role != null && userId != null) {
            Intent i = role.equals("admin") ? new Intent(this, AdminActivity.class) : new Intent(this, HomeActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername1);
        etPassword = findViewById(R.id.etPassword1);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString();
            String password = etPassword.getText().toString();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            usersRef.child(username).addListenerForSingleValueEvent(new ValueEventListener() {
                public void onDataChange(DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String storedPass = snapshot.child("password").getValue(String.class);
                        if (password.equals(storedPass)) {
                            String role = snapshot.child("role").getValue(String.class);
                            boolean isAdmin = role != null && role.equalsIgnoreCase("admin");

                            Intent i = isAdmin ? new Intent(LoginActivity.this, AdminActivity.class)
                                    : new Intent(LoginActivity.this, HomeActivity.class);
                            i.putExtra("userId", username);
                            startActivity(i);

                            SharedPreferences.Editor editor = getSharedPreferences("MyPrefs", MODE_PRIVATE).edit();
                            editor.putString("role", isAdmin ? "admin" : "staff");
                            editor.putString("userId", username);
                            editor.apply();

                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this, "Wrong password", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                    }
                }

                public void onCancelled(DatabaseError error) {}
            });
        });

        tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegistrationActivity.class)));
    }
}