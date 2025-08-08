package com.example.leavemarker;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import com.example.leavemarker.ui.AdminActivity;
import com.example.leavemarker.ui.HomeActivity;
import com.google.firebase.FirebaseApp;

public class MainActivity extends AppCompatActivity {
    EditText etPhone;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // ✅ Initialize Firebase
        FirebaseApp.initializeApp(this);

        setContentView(R.layout.activity_main);
        etPhone = findViewById(R.id.etPhone);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            if (phone.equals("admin")) {
                startActivity(new Intent(this, AdminActivity.class));
            } else {
                Intent i = new Intent(this, HomeActivity.class);
                i.putExtra("userId", phone);
                startActivity(i);
            }
        });
    }
}
