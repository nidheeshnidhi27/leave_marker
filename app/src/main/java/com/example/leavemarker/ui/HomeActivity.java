package com.example.leavemarker.ui;

import static com.example.leavemarker.helper.NotificationHelper.sendNotificationToUser;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.leavemarker.R;
import com.example.leavemarker.adapter.LeaveAdapter;
import com.example.leavemarker.adapter.LeaveAdapterForStaff;
import com.example.leavemarker.fragment.LeaveCalendarDialogFragment;
import com.example.leavemarker.helper.NotificationHelper;
import com.example.leavemarker.model.Leave;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.*;

import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HomeActivity extends AppCompatActivity {
    String userId;
    EditText  etReason;
    TextView etDate;
    Button btnSubmit;
    RecyclerView rvLeaves;
    DatabaseReference leavesRef;
    LeaveAdapterForStaff adapter;
    List<Leave> leaveList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.homeToolbar);
        setSupportActionBar(toolbar);

        userId = getIntent().getStringExtra("userId");
        etDate = findViewById(R.id.etDate);
        etReason = findViewById(R.id.etReason);
        btnSubmit = findViewById(R.id.btnSubmit);
        rvLeaves = findViewById(R.id.rvLeaves);
        leavesRef = FirebaseDatabase.getInstance().getReference("leaves").child(userId);

        // 🗓️ Show calendar when clicking date field
        etDate.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (DatePicker view, int selectedYear, int selectedMonth, int selectedDay) -> {
                        // Format date as DD-MM-YYYY
                        String formattedDate = String.format("%02d-%02d-%04d", selectedDay, selectedMonth + 1, selectedYear);
                        etDate.setText(formattedDate);
                    }, year, month, day);

            datePickerDialog.show();
        });

        btnSubmit.setOnClickListener(v -> {
            String date = etDate.getText().toString();
            String reason = etReason.getText().toString();

            if (date.isEmpty() || reason.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
            DatabaseReference leavesRef = FirebaseDatabase.getInstance().getReference("leaves");

            // Step 1: Get current user's role
            usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot userSnapshot) {
                    String currentUserRole = userSnapshot.child("role").getValue(String.class);

                    if (currentUserRole == null) {
                        Toast.makeText(HomeActivity.this, "Role not found for user", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Step 2: Check if any other user with same role already has leave on that date
                    leavesRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot allLeavesSnapshot) {
                            List<String> usersWithLeaveOnDate = new ArrayList<>();

                            for (DataSnapshot userLeavesSnap : allLeavesSnapshot.getChildren()) {
                                String otherUserId = userLeavesSnap.getKey();

                                if (otherUserId == null || otherUserId.equals(userId)) continue;

                                for (DataSnapshot leaveSnap : userLeavesSnap.getChildren()) {
                                    String leaveDate = leaveSnap.child("date").getValue(String.class);
                                    if (date.equals(leaveDate)) {
                                        usersWithLeaveOnDate.add(otherUserId);
                                        break;
                                    }
                                }
                            }

                            if (usersWithLeaveOnDate.isEmpty()) {
                                saveLeave(date, reason);
                                return;
                            }

                            // Step 3: Check roles of these users
                            final boolean[] conflictFound = {false};
                            final int[] processed = {0};

                            for (String uid : usersWithLeaveOnDate) {
                                usersRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot otherUserSnap) {
                                        String otherRole = otherUserSnap.child("role").getValue(String.class);
                                        if (currentUserRole.equals(otherRole)) {
                                            conflictFound[0] = true;
                                        }

                                        processed[0]++;
                                        if (processed[0] == usersWithLeaveOnDate.size()) {
                                            if (conflictFound[0]) {
                                                Toast.makeText(HomeActivity.this,
                                                        "Your partner is on leave on this day. Please contact admin.",
                                                        Toast.LENGTH_LONG).show();
                                            } else {
                                                saveLeave(date, reason);
                                            }
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {}
                                });
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
        });



        adapter = new LeaveAdapterForStaff(leaveList);
        rvLeaves.setLayoutManager(new LinearLayoutManager(this));
        rvLeaves.setAdapter(adapter);

        leavesRef.addValueEventListener(new ValueEventListener() {
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                leaveList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Leave l = snap.getValue(Leave.class);
                    leaveList.add(l);
                }

                // Sort by timestamp DESC (most recent first)
                leaveList.sort((a, b) -> Long.compare(b.timestamp, a.timestamp));

                adapter.notifyDataSetChanged();
            }

            public void onCancelled(@NonNull DatabaseError error) {}
        });

    }

    private void saveLeave(String date, String reason) {
        Leave leave = new Leave(date, reason, "pending");

        getAdminUid(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot adminSnapshot : dataSnapshot.getChildren()) {
                    String adminUid = adminSnapshot.getKey(); // ✅ This is the UID (username in your case)
                    sendNotificationToUser(adminUid, "New Leave Request", "A staff member submitted a leave.");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle error
            }
        });

        String key = leavesRef.push().getKey(); // Generate a unique key
        leavesRef.child(key).setValue(leave)
                .addOnSuccessListener(aVoid -> Toast.makeText(HomeActivity.this, "Leave applied", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(HomeActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void getAdminUid(ValueEventListener listener) {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Query query = usersRef.orderByChild("role").equalTo("admin").limitToFirst(1);

        query.addListenerForSingleValueEvent(listener);
    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            getSharedPreferences("MyPrefs", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}
