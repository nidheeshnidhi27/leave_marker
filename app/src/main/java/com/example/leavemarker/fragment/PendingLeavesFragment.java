package com.example.leavemarker.fragment;


import android.annotation.SuppressLint;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.leavemarker.LeaveWithUser;
import com.example.leavemarker.R;
import com.example.leavemarker.adapter.LeaveAdapter;
import com.example.leavemarker.model.Leave;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class PendingLeavesFragment extends Fragment {

    RecyclerView recyclerView;
    LeaveAdapter adapter;
    List<LeaveWithUser> leaveList = new ArrayList<>();
    DatabaseReference ref = FirebaseDatabase.getInstance().getReference("leaves");

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_leave_list, container, false);

        recyclerView = view.findViewById(R.id.rvLeaves);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new LeaveAdapter(leaveList, true, (userId, date, newStatus) ->
                ref.child(userId).child(date).child("status").setValue(newStatus));

        recyclerView.setAdapter(adapter);

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                leaveList.clear();
                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    String userId = userSnap.getKey();
                    for (DataSnapshot leaveSnap : userSnap.getChildren()) {
                        Leave leave = leaveSnap.getValue(Leave.class);
                        if (leave != null && "pending".equalsIgnoreCase(leave.status)) {
                            leave.date = leave.date != null ? leave.date : leaveSnap.getKey();
                            leave.userId = userId;
                            leaveList.add(new LeaveWithUser(userId, leave, leaveSnap.getKey()));
                        }
                    }
                }

                // 🔽 Sort based on timestamp (ascending)
                leaveList.sort((l1, l2) -> Long.compare(l1.leave.timestamp, l2.leave.timestamp));

                adapter.notifyDataSetChanged();
            }


            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        return view;
    }
}
